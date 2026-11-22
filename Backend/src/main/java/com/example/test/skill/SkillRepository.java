package com.example.test.skill;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

@Repository
public class SkillRepository {

    private final JdbcTemplate jdbcTemplate;

    public SkillRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SkillItem> search(String q, int limit){
        String keyword = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        // LIKE 의 % _ 를 글자 그대로 찾게 ! 로 이스케이프한다(쿼리는 ESCAPE '!', 공고 검색과 같은 방식)
        String escaped = keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        String pattern = "%" + escaped + "%";

        String sql = "SELECT k.skill_id, k.name, k.category FROM skill k "
                + "WHERE k.is_active = 1 "
                + "AND (LOWER(k.name) LIKE ? ESCAPE '!' "
                + "OR EXISTS (SELECT 1 FROM skill_alias a "
                + "WHERE a.skill_id = k.skill_id AND a.alias LIKE ? ESCAPE '!' )) "
                + "ORDER BY k.name "
                + "FETCH FIRST ? ROWS ONLY";

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> new SkillItem(
                        rs.getInt("skill_id"),
                        rs.getString("name"),
                        rs.getString("category")),
                pattern, pattern, limit);
    }
}
