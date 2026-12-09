package numenology.research;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerKnowledge {

    private final Map<String, Long> suspected = new HashMap<>();
    private final Set<String> completed = new HashSet<>();
    private final Map<String, Long> cooldowns = new HashMap<>();

    // Дополнительные страницы исследований: подозрение и изученность
    private final Map<String, Long> suspectedPages = new HashMap<>();
    private final Set<String> completedPages = new HashSet<>();

    // =========================
    // SUSPECTED
    // =========================

    public PlayerKnowledge() {
        // Базовое знание, доступное всегда и всем с самого начала
        this.completed.add("numenology:natural_science");
    }

    public void addSuspected(String id, long expireTime) {
        suspected.put(id, expireTime);
    }

    public boolean hasSuspected(String id) {
        return suspected.containsKey(id);
    }

    public void removeSuspected(String id) {
        suspected.remove(id);
    }

    public Map<String, Long> getAllSuspected() {
        return suspected;
    }

    // =========================
    // COMPLETED
    // =========================

    public void addCompleted(String id) {
        completed.add(id);
    }

    public boolean hasCompleted(String id) {
        return completed.contains(id);
    }

    public Set<String> getCompleted() {
        return completed;
    }

    // =========================
    // RESEARCH PAGES
    // =========================

    public void addSuspectedPage(String id, long expireTime) {
        suspectedPages.put(id, expireTime);
    }

    public boolean hasSuspectedPage(String id) {
        return suspectedPages.containsKey(id);
    }

    public void removeSuspectedPage(String id) {
        suspectedPages.remove(id);
    }

    public Map<String, Long> getAllSuspectedPages() {
        return suspectedPages;
    }

    public void addCompletedPage(String id) {
        completedPages.add(id);
    }

    public boolean hasCompletedPage(String id) {
        return completedPages.contains(id);
    }

    public Set<String> getCompletedPages() {
        return completedPages;
    }

    // =========================
    // REQUIREMENTS
    // =========================

    public boolean canComplete(String id) {

        var entry = KnowledgeRegistry.get(id);

        if (entry == null) return true;
        if (entry.requirements == null || entry.requirements.isEmpty()) return true;

        for (String req : entry.requirements) {
            if (!hasCompleted(req)) return false;
        }

        return true;
    }

    // =========================
    // COOLDOWN
    // =========================

    public void setCooldown(String id, long time) {
        cooldowns.put(id, time);
    }

    public boolean isOnCooldown(String id, long currentTime) {
        return cooldowns.containsKey(id) && cooldowns.get(id) > currentTime;
    }

    public void clearCooldowns() {
        cooldowns.clear();
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();

        NbtCompound suspectedTag = new NbtCompound();
        for (var entry : suspected.entrySet()) {
            suspectedTag.putLong(entry.getKey(), entry.getValue());
        }

        NbtCompound cooldownTag = new NbtCompound();
        for (var entry : cooldowns.entrySet()) {
            cooldownTag.putLong(entry.getKey(), entry.getValue());
        }

        NbtList completedList = new NbtList();
        for (String id : completed) {
            completedList.add(NbtString.of(id));
        }

        NbtCompound suspectedPagesTag = new NbtCompound();
        for (var entry : suspectedPages.entrySet()) {
            suspectedPagesTag.putLong(entry.getKey(), entry.getValue());
        }

        NbtList completedPagesList = new NbtList();
        for (String id : completedPages) {
            completedPagesList.add(NbtString.of(id));
        }

        nbt.put("Suspected", suspectedTag);
        nbt.put("Cooldowns", cooldownTag);
        nbt.put("Completed", completedList);
        nbt.put("SuspectedPages", suspectedPagesTag);
        nbt.put("CompletedPages", completedPagesList);

        return nbt;
    }

    public static PlayerKnowledge fromNbt(NbtCompound nbt) {
        PlayerKnowledge data = new PlayerKnowledge();

        if (nbt.contains("Suspected")) {
            NbtCompound suspectedTag = nbt.getCompound("Suspected");
            for (String key : suspectedTag.getKeys()) {
                data.suspected.put(key, suspectedTag.getLong(key));
            }
        }

        if (nbt.contains("Cooldowns")) {
            NbtCompound cooldownTag = nbt.getCompound("Cooldowns");
            for (String key : cooldownTag.getKeys()) {
                data.cooldowns.put(key, cooldownTag.getLong(key));
            }
        }

        if (nbt.contains("Completed")) {
            NbtList list = nbt.getList("Completed", 8); // 8 = string
            for (int i = 0; i < list.size(); i++) {
                data.completed.add(list.getString(i));
            }
        }

        if (nbt.contains("SuspectedPages")) {
            NbtCompound suspectedPagesTag = nbt.getCompound("SuspectedPages");
            for (String key : suspectedPagesTag.getKeys()) {
                data.suspectedPages.put(key, suspectedPagesTag.getLong(key));
            }
        }

        if (nbt.contains("CompletedPages")) {
            NbtList list = nbt.getList("CompletedPages", 8); // 8 = string
            for (int i = 0; i < list.size(); i++) {
                data.completedPages.add(list.getString(i));
            }
        }

        return data;
    }
}