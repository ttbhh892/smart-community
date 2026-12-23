package com.example.SmartCommunity.agent;

import com.example.SmartCommunity.model.HouseBindingApplication;
import com.example.SmartCommunity.model.RepairIssue;
import com.example.SmartCommunity.model.RewardItem;
import com.example.SmartCommunity.repository.HouseBindingApplicationRepository;
import com.example.SmartCommunity.repository.NotificationMessageRepository;
import com.example.SmartCommunity.repository.PointsAccountRepository;
import com.example.SmartCommunity.repository.RepairIssueRepository;
import com.example.SmartCommunity.repository.RewardItemRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AgentToolService {
    private final PointsAccountRepository pointsAccountRepository;
    private final RepairIssueRepository repairIssueRepository;
    private final HouseBindingApplicationRepository bindingRepository;
    private final NotificationMessageRepository notificationRepository;
    private final RewardItemRepository rewardItemRepository;

    public AgentToolService(
            PointsAccountRepository pointsAccountRepository,
            RepairIssueRepository repairIssueRepository,
            HouseBindingApplicationRepository bindingRepository,
            NotificationMessageRepository notificationRepository,
            RewardItemRepository rewardItemRepository) {
        this.pointsAccountRepository = pointsAccountRepository;
        this.repairIssueRepository = repairIssueRepository;
        this.bindingRepository = bindingRepository;
        this.notificationRepository = notificationRepository;
        this.rewardItemRepository = rewardItemRepository;
    }

    public ToolResult execute(Long userID, String query) {
        List<String> names = new ArrayList<>();
        List<String> outputs = new ArrayList<>();
        boolean procedureQuestion = isProcedureQuestion(query);
        if (containsAny(query, "积分", "余额")) {
            names.add("query_points_account");
            int points = pointsAccountRepository.findByUserID(userID)
                    .map(account -> account.getAvailablePoints()).orElse(0);
            outputs.add("当前居民可用积分：" + points + "。仅可查询，兑换仍需居民在权益页面主动确认。");
        }
        if (!procedureQuestion && containsAny(query, "报修", "工单", "维修进度")) {
            names.add("query_my_repairs");
            List<RepairIssue> issues = repairIssueRepository.findAllByResidentID(userID);
            String summary = issues.stream().sorted((a, b) -> b.getRepairIssueStart().compareTo(a.getRepairIssueStart()))
                    .limit(5)
                    .map(item -> "#" + item.getId() + " " + item.getRepairIssueTitle() + "（" + item.getRepairIssueStatus() + "）")
                    .reduce((a, b) -> a + "；" + b).orElse("暂无报修记录");
            outputs.add("当前居民最近报修：" + summary);
        }
        if (!procedureQuestion && containsAny(query, "房屋", "绑定", "审核")) {
            names.add("query_house_bindings");
            List<HouseBindingApplication> applications = bindingRepository.findAllByResidentIDOrderByCreatedAtDesc(userID);
            String summary = applications.stream().limit(5)
                    .map(item -> item.getBuildingName() + item.getUnitName() + item.getRoomNumber() + "（" + item.getStatus() + "）")
                    .reduce((a, b) -> a + "；" + b).orElse("暂无房屋绑定申请");
            outputs.add("当前居民房屋绑定记录：" + summary);
        }
        if (containsAny(query, "未读", "消息", "通知")) {
            names.add("query_unread_notifications");
            outputs.add("当前居民未读消息数量：" + notificationRepository.countByReceiverIDAndReadFlagFalse(userID) + "。");
        }
        if (containsAny(query, "权益", "兑换", "礼品")) {
            names.add("list_available_rewards");
            List<RewardItem> rewards = rewardItemRepository.findAllByEnabledTrueOrderByCreatedAtDesc();
            String summary = rewards.stream().filter(item -> item.getStock() > 0).limit(8)
                    .map(item -> item.getRewardName() + "（" + item.getPointsPrice() + "积分，库存" + item.getStock() + "）")
                    .reduce((a, b) -> a + "；" + b).orElse("当前暂无可兑换权益");
            outputs.add("当前可兑换权益：" + summary);
        }
        return new ToolResult(names, outputs);
    }

    private boolean isProcedureQuestion(String query) {
        return containsAny(query, "怎么", "如何", "怎样", "步骤", "流程", "在哪里", "去哪")
                && containsAny(query, "提交", "申请", "发布", "绑定", "报修", "办理");
    }

    private boolean containsAny(String text, String... words) {
        if (text == null) return false;
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }

    public record ToolResult(List<String> names, List<String> outputs) {}
}
