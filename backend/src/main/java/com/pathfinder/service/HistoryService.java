package com.pathfinder.service;

import com.pathfinder.domain.HistoryType;
import com.pathfinder.dto.RoadmapDtos.HistoryView;
import com.pathfinder.entity.LearningHistory;
import com.pathfinder.entity.UserAccount;
import com.pathfinder.repository.LearningHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoryService {
    private final LearningHistoryRepository history;
    public HistoryService(LearningHistoryRepository history) { this.history = history; }
    public void record(UserAccount user, HistoryType type, String message) {
        LearningHistory item = new LearningHistory(); item.setUser(user); item.setType(type); item.setMessage(message); history.save(item);
    }
    public List<HistoryView> list(Long userId) {
        return history.findTop30ByUserIdOrderByCreatedAtDesc(userId).stream().map(h -> new HistoryView(h.getType().name(), h.getMessage(), h.getCreatedAt())).toList();
    }
}
