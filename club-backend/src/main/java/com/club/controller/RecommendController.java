package com.club.controller;

import com.club.common.Result;
import com.club.entity.ClubMember;
import com.club.entity.SportsActivity;
import com.club.entity.SportsVenue;
import com.club.repository.ClubMemberRepository;
import com.club.repository.SportsActivityRepository;
import com.club.repository.SportsVenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final ClubMemberRepository memberRepository;
    private final SportsActivityRepository activityRepository;
    private final SportsVenueRepository venueRepository;

    @GetMapping("/{memberId}")
    public Result<?> recommend(@PathVariable Long memberId) {
        Optional<ClubMember> opt = memberRepository.findById(memberId);
        if (opt.isEmpty()) return Result.notFound("会员不存在");
        ClubMember member = opt.get();

        int age = member.getBirthday() != null ?
                Period.between(member.getBirthday(), LocalDate.now()).getYears() : 25;
        String gender = member.getGender() != null ? member.getGender() : "男";
        double weight = member.getWeight() != null ? member.getWeight() : 70;
        double height = member.getHeight() != null ? member.getHeight() : 170;
        double bmi = weight / ((height / 100) * (height / 100));

        // 1. 推荐场馆
        List<Map<String, Object>> venueRecs = recommendVenues(gender, age, bmi);

        // 2. 推荐运动策略
        List<Map<String, Object>> strategies = recommendStrategies(gender, age, bmi, weight);

        // 3. 推荐课程活动
        List<SportsActivity> activityRecs = recommendActivities(gender, age, bmi);

        // 4. 当前进行中的活动
        List<SportsActivity> ongoingActivities = activityRepository.findByStatus("ONGOING",
                PageRequest.of(0, 50)).getContent();

        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        result.put("bmi", String.format("%.1f", bmi));
        result.put("bmiLevel", bmiLevel(bmi));
        result.put("age", age);
        result.put("venueRecommendations", venueRecs);
        result.put("strategies", strategies);
        result.put("activityRecommendations", activityRecs);
        result.put("ongoingActivities", ongoingActivities);
        return Result.success(result);
    }

    @GetMapping("/venue/{venueId}/activities")
    public Result<?> venueActivities(@PathVariable Long venueId) {
        List<SportsVenue> venues = venueRepository.findAll();
        SportsVenue venue = venues.stream().filter(v -> v.getId().equals(venueId)).findFirst().orElse(null);
        if (venue == null) return Result.notFound("场馆不存在");

        LocalDateTime now = LocalDateTime.now();
        List<SportsActivity> all = activityRepository.findAll();
        List<SportsActivity> current = all.stream()
                .filter(a -> a.getVenueId() != null && a.getVenueId().equals(venueId))
                .filter(a -> a.getStartTime() != null && a.getEndTime() != null)
                .filter(a -> a.getStartTime().isBefore(now.plusHours(2)) && a.getEndTime().isAfter(now.minusHours(1)))
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("venue", venue);
        result.put("activities", current);
        return Result.success(result);
    }

    // ==================== 推荐引擎 ====================

    private List<Map<String, Object>> recommendVenues(String gender, int age, double bmi) {
        List<Map<String, Object>> recs = new ArrayList<>();
        List<SportsVenue> venues = venueRepository.findAll();

        for (SportsVenue v : venues) {
            String type = v.getSportType();
            int score = 50;
            String reason = "适合大多数人群";

            if ("SWIMMING".equals(type)) {
                if (bmi > 28) { score = 95; reason = "游泳对关节零冲击，超重人群的理想运动"; }
                else if (bmi > 24) { score = 85; reason = "水上运动有效减脂，保护膝盖"; }
                else { score = 70; reason = "全身性运动，增强心肺功能"; }
            } else if ("YOGA".equals(type)) {
                if ("女".equals(gender) && age > 30) { score = 90; reason = "提升柔韧性，缓解办公室久坐疲劳"; }
                else if ("女".equals(gender)) { score = 80; reason = "塑造体型，减压放松"; }
                else { score = 60; reason = "改善体态，增强核心力量"; }
            } else if ("GYM".equals(type)) {
                if (age < 35 && "男".equals(gender)) { score = 90; reason = "增肌塑形，提升力量水平"; }
                else if (bmi > 24) { score = 80; reason = "有氧+力量结合，高效燃脂"; }
                else { score = 65; reason = "器械训练，全面提升体能"; }
            } else if ("BASKETBALL".equals(type)) {
                if (age < 30 && "男".equals(gender)) { score = 85; reason = "高强度对抗，释放运动激情"; }
                else if (age < 25) { score = 70; reason = "团队运动，结交球友"; }
                else { score = 45; reason = "注意运动强度，做好热身"; }
            } else if ("BADMINTON".equals(type)) {
                score = 75; reason = "趣味性强，适合各年龄段，锻炼反应能力";
            } else if ("FOOTBALL".equals(type)) {
                if (age < 30 && "男".equals(gender)) { score = 80; reason = "团队协作，高强度有氧"; }
                else { score = 40; reason = "强度较大，注意防护"; }
            } else if ("TENNIS".equals(type)) {
                score = 70; reason = "优雅的有氧运动，锻炼全身协调性";
            } else {
                score = 60; reason = "户外运动，放松身心";
            }

            Map<String, Object> rec = new HashMap<>();
            rec.put("venue", v);
            rec.put("score", score);
            rec.put("reason", reason);
            recs.add(rec);
        }

        recs.sort((a, b) -> ((Integer) b.get("score")).compareTo((Integer) a.get("score")));
        return recs.subList(0, Math.min(4, recs.size()));
    }

    private List<Map<String, Object>> recommendStrategies(String gender, int age, double bmi, double weight) {
        List<Map<String, Object>> strategies = new ArrayList<>();

        if (bmi > 28) {
            strategies.add(Map.of("title", "减重优先", "content", "BMI=" + String.format("%.1f", bmi) + "，建议以低冲击有氧为主：游泳40分钟+快走30分钟，每周5次", "icon", "TrendCharts"));
            strategies.add(Map.of("title", "饮食控制", "content", "每日热量摄入控制在1800-2000大卡，蛋白质占比30%，减少精制碳水", "icon", "Dish"));
        } else if (bmi > 24) {
            strategies.add(Map.of("title", "有氧+力量组合", "content", "建议HIIT训练20分钟+器械力量30分钟，每周4次，逐步提高强度", "icon", "TrendCharts"));
        } else if (bmi < 18.5) {
            strategies.add(Map.of("title", "增肌计划", "content", "以力量训练为主，深蹲/卧推/硬拉三大项，配合高蛋白饮食，每周4-5次", "icon", "TrendCharts"));
        } else {
            strategies.add(Map.of("title", "维持体能", "content", "BMI标准，建议多样化训练：有氧+力量+柔韧各1次/周，保持运动习惯", "icon", "TrendCharts"));
        }

        if (age > 40) {
            strategies.add(Map.of("title", "关节保护", "content", "建议运动前充分热身15分钟，选择游泳/椭圆机替代跑步，补充氨糖", "icon", "Warning"));
        }
        if ("女".equals(gender)) {
            strategies.add(Map.of("title", "女性专属", "content", "推荐瑜伽+普拉提组合，改善体态，预防骨质疏松，每周2-3次", "icon", "Star"));
        }
        if (age < 25) {
            strategies.add(Map.of("title", "运动黄金期", "content", "正值体能巅峰，建议每周3次高强度训练+2次团队运动，建立终身运动习惯", "icon", "Trophy"));
        }

        strategies.add(Map.of("title", "补水提醒", "content", "运动时每15-20分钟补水150-200ml，全天饮水不少于" + (int)(weight * 30) + "ml", "icon", "Dish"));
        return strategies;
    }

    private List<SportsActivity> recommendActivities(String gender, int age, double bmi) {
        List<SportsActivity> all = activityRepository.findByStatus("UPCOMING", PageRequest.of(0, 100)).getContent();

        String preferredType = null;
        if (bmi > 28) preferredType = "SWIMMING";
        else if (bmi > 24 && "女".equals(gender)) preferredType = "YOGA";
        else if (bmi > 24) preferredType = "GYM";
        else if (age < 30) preferredType = "BASKETBALL";
        else preferredType = "BADMINTON";

        List<SportsActivity> recs = new ArrayList<>();
        for (SportsActivity a : all) {
            if (a.getSportType() != null && a.getSportType().equals(preferredType)) {
                recs.add(a);
            }
        }
        if (recs.size() < 3) {
            for (SportsActivity a : all) {
                if (!recs.contains(a)) recs.add(a);
                if (recs.size() >= 3) break;
            }
        }
        return recs.subList(0, Math.min(5, recs.size()));
    }

    private String bmiLevel(double bmi) {
        if (bmi < 18.5) return "偏瘦";
        if (bmi < 24) return "标准";
        if (bmi < 28) return "偏胖";
        return "肥胖";
    }
}
