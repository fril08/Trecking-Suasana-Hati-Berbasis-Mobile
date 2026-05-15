package com.example.embun.data.repository;

import androidx.lifecycle.LiveData;

import com.example.embun.data.EmbunDatabase;
import com.example.embun.data.dao.EntryDao;
import com.example.embun.data.dao.EntryTagDao;
import com.example.embun.data.dao.TagDao;
import com.example.embun.data.entity.Entry;
import com.example.embun.data.entity.EntryTagCrossRef;
import com.example.embun.data.entity.Tag;
import com.example.embun.data.pojo.EntryWithTags;
import com.example.embun.data.pojo.MoodCount;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Single source of truth for entry-related data operations.
 * Wraps Room DAOs and provides transactional save/delete logic.
 */
public class EntryRepository {

    public interface SaveCallback {
        void onSaved(long entryId);
        default void onError(Throwable t) {}
    }

    public interface SimpleCallback {
        void onComplete();
    }

    private final EntryDao entryDao;
    private final TagDao tagDao;
    private final EntryTagDao entryTagDao;
    private final EmbunDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public EntryRepository(EntryDao entryDao, TagDao tagDao, EntryTagDao entryTagDao, EmbunDatabase database) {
        this.entryDao = entryDao;
        this.tagDao = tagDao;
        this.entryTagDao = entryTagDao;
        this.database = database;
    }

    public ExecutorService getExecutor() {
        return executor;
    }

    // --- Reads (LiveData; safe on main thread) ---

    public LiveData<List<EntryWithTags>> observeAllEntries() {
        return entryDao.getAll();
    }

    public LiveData<EntryWithTags> observeEntryWithTagsById(long id) {
        return entryDao.getWithTagsById(id);
    }

    public LiveData<Entry> observeEntryById(long id) {
        return entryDao.getById(id);
    }

    public LiveData<Entry> observeEntryByDate(String date) {
        return entryDao.getByDate(date);
    }

    public LiveData<List<Entry>> observeEntriesByMonth(String yearMonth) {
        return entryDao.getByMonth(yearMonth);
    }

    public LiveData<List<EntryWithTags>> searchByKeyword(String keyword) {
        return entryDao.searchByKeyword(keyword);
    }

    public LiveData<List<EntryWithTags>> filterByMood(String mood) {
        return entryDao.filterByMood(mood);
    }

    public LiveData<List<EntryWithTags>> filterByTag(long tagId) {
        return entryTagDao.filterEntriesByTag(tagId);
    }

    public LiveData<Integer> countByMonth(String yearMonth) {
        return entryDao.countByMonth(yearMonth);
    }

    public LiveData<List<MoodCount>> moodDistributionByMonth(String yearMonth) {
        return entryDao.getMoodDistribution(yearMonth);
    }

    public LiveData<List<Tag>> observeAllTagsByUsage() {
        return tagDao.getAllSortedByUsage();
    }

    public List<Tag> getTagsByUsageOnce() {
        return tagDao.getAllSortedByUsageOnce();
    }

    // --- Writes (background) ---

    /**
     * Save an entry with its tag set. If the entry has id == 0 it is inserted;
     * otherwise it is updated. Old tag relations are replaced.
     *
     * Per EC-01 (03_USER_FLOWS.md): one entry per date. If a row already exists
     * for entry.entryDate, we transparently convert this into an update so the
     * caller never sees a UNIQUE-constraint exception.
     */
    public void saveEntry(Entry entry, List<String> tagNames, SaveCallback callback) {
        executor.execute(() -> {
            try {
                long now = System.currentTimeMillis();
                entry.updatedAt = now;
                long entryId;

                if (entry.id == 0L) {
                    // Insert path — but first check whether the date is already taken.
                    Entry existingForDate = entryDao.getByDateOnce(entry.entryDate);
                    if (existingForDate != null) {
                        // Promote to update on the existing row.
                        entry.id = existingForDate.id;
                        entry.createdAt = existingForDate.createdAt;
                        entryDao.update(entry);
                        entryId = entry.id;
                        decrementAndClearTagsFor(entryId);
                    } else {
                        entry.createdAt = now;
                        entryId = entryDao.insert(entry);
                        entry.id = entryId;
                    }
                } else {
                    entryDao.update(entry);
                    entryId = entry.id;
                    decrementAndClearTagsFor(entryId);
                }

                attachTags(entryId, tagNames);

                if (callback != null) {
                    callback.onSaved(entryId);
                }
            } catch (Throwable t) {
                if (callback != null) {
                    callback.onError(t);
                }
            }
        });
    }

    private void decrementAndClearTagsFor(long entryId) {
        List<Long> oldTagIds = entryTagDao.getTagIdsForEntry(entryId);
        for (Long oldTagId : oldTagIds) {
            tagDao.decrementUsage(oldTagId);
        }
        entryTagDao.deleteByEntry(entryId);
    }

    private void attachTags(long entryId, List<String> tagNames) {
        if (tagNames == null) return;
        List<String> seen = new ArrayList<>();
        for (String rawName : tagNames) {
            String name = sanitizeTagName(rawName);
            if (name.isEmpty() || seen.contains(name)) continue;
            seen.add(name);

            Tag existing = tagDao.getByName(name);
            long tagId;
            if (existing == null) {
                Tag tag = new Tag(name);
                tag.usageCount = 1;
                tagId = tagDao.insert(tag);
                if (tagId == -1L) {
                    existing = tagDao.getByName(name);
                    if (existing != null) {
                        tagId = existing.id;
                        tagDao.incrementUsage(tagId);
                    } else {
                        continue;
                    }
                }
            } else {
                tagId = existing.id;
                tagDao.incrementUsage(tagId);
            }
            entryTagDao.insert(new EntryTagCrossRef(entryId, tagId));
        }
    }

    public void deleteEntry(Entry entry, SimpleCallback callback) {
        executor.execute(() -> {
            List<Long> tagIds = entryTagDao.getTagIdsForEntry(entry.id);
            for (Long tid : tagIds) {
                tagDao.decrementUsage(tid);
            }
            entryDao.delete(entry);
            if (callback != null) callback.onComplete();
        });
    }

    public void deleteAllData(SimpleCallback callback) {
        executor.execute(() -> {
            database.runInTransaction(() -> {
                entryDao.deleteAll();
                tagDao.deleteAll();
                // entry_tag_cross_ref rows are removed by FK CASCADE
            });
            if (callback != null) callback.onComplete();
        });
    }

    public void getEntryByDateAsync(String date, java.util.function.Consumer<Entry> consumer) {
        executor.execute(() -> {
            Entry result = entryDao.getByDateOnce(date);
            consumer.accept(result);
        });
    }

    public void getEntryWithTagsAsync(long id, java.util.function.Consumer<EntryWithTags> consumer) {
        executor.execute(() -> {
            EntryWithTags result = entryDao.getWithTagsByIdOnce(id);
            consumer.accept(result);
        });
    }

    private static String sanitizeTagName(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase();
        // Replace whitespace runs with underscore, strip leading '#'.
        if (s.startsWith("#")) s = s.substring(1);
        s = s.replaceAll("\\s+", "_");
        // Strip anything that isn't letter/digit/underscore.
        s = s.replaceAll("[^a-z0-9_]", "");
        return s;
    }
}
