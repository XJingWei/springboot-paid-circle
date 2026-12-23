package dev.samples.circle;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.*;

@RestController
@CrossOrigin(origins="http://127.0.0.1:4186")
@RequestMapping("/api")
public class CircleApi {
    private final JdbcTemplate db;

    public CircleApi(JdbcTemplate db) {
        this.db = db;
    }

    static final long TERM = java.time.Duration.ofDays(30).toMillis();
    record Lesson(String club, String title, int cents, String preview, String article) {}
    record Access(Lesson lesson, long until, boolean active, List<Receipt> orders) {}
    record Receipt(long id, int cents, boolean confirmed) {}
    record Request(@NotBlank @Pattern(regexp="[a-zA-Z0-9_-]{1,64}") String token) {}

    private static final List<Lesson> CATALOG = List.of(
        new Lesson("photo","摄影研习社 · 窗边人像",1900,"同一扇窗，换一个角度就能改变面部光影。",
            "让人物与窗户呈四十五度角。先拍一张，再在暗侧放一张白纸反光。比较眼窝、鼻影和面颊的明暗变化。"),
        new Lesson("writing","写作练习室 · 开篇",2900,"用一个动作把人物带进故事。",
            "删掉第一段的背景，保留人物正在做的事。把背景拆成三个细节，分别藏进动作、对话和周围的物品。")
    );

    private long expiry(String reader, String club, boolean lock) {
        var times = db.query("SELECT until_ms FROM memberships WHERE reader=? AND club=?"
            + (lock ? " FOR UPDATE" : ""), (rs,i) -> rs.getLong(1),reader,club);
        if (times.isEmpty()) throw new ResponseStatusException(NOT_FOUND,"圈子或演示身份不存在");
        return times.get(0);
    }

    private Lesson lesson(String club) {
        return CATALOG.stream().filter(l -> l.club.equals(club)).findFirst().orElseThrow();
    }

    @GetMapping("/demo/{reader}/{club}")
    public Access read(@PathVariable String reader, @PathVariable String club) {
        long until = expiry(reader,club,false);
        boolean active = until > System.currentTimeMillis();
        Lesson l = lesson(club);
        Lesson visible = active ? l : new Lesson(club,l.title,l.cents,l.preview,null);
        var orders = db.query("SELECT id,cents,confirmed FROM orders WHERE reader=? AND club=? ORDER BY id DESC",
            (rs,i) -> new Receipt(rs.getLong(1),rs.getInt(2),rs.getBoolean(3)), reader,club);
        return new Access(visible,until,active,orders);
    }

    @PostMapping("/demo/{reader}/{club}/orders")
    @Transactional
    public long checkout(@PathVariable String reader, @PathVariable String club, @Valid @RequestBody Request request) {
        expiry(reader,club,true);
        var ids = db.query("SELECT id FROM orders WHERE reader=? AND club=? AND token=?",
            (rs,i) -> rs.getLong(1),reader,club,request.token);
        if (!ids.isEmpty()) return ids.get(0);
        db.update("INSERT INTO orders(reader,club,token,cents) VALUES(?,?,?,?)",
                reader,club,request.token,lesson(club).cents);
        return db.queryForObject("SELECT id FROM orders WHERE reader=? AND club=? AND token=?",
            Long.class, reader,club,request.token);
    }

    // Local simulation only. Do not expose this endpoint on a public service.
    @PostMapping("/demo/{reader}/{club}/orders/{id}/simulate")
    @Transactional
    public void simulate(@PathVariable String reader, @PathVariable String club, @PathVariable long id) {
        long until = expiry(reader,club,true);
        int changed = db.update("""
            UPDATE orders SET confirmed=TRUE WHERE id=? AND reader=? AND club=? AND confirmed=FALSE
            """,id,reader,club);
        if (changed==0) {
            if (db.queryForObject("SELECT COUNT(*) FROM orders WHERE id=? AND reader=? AND club=?",
                    Integer.class,id,reader,club)==0)
                throw new ResponseStatusException(NOT_FOUND,"订单不属于当前读者与圈子");
            return;
        }
        long next = Math.max(until,System.currentTimeMillis()) + TERM;
        db.update("UPDATE memberships SET until_ms=? WHERE reader=? AND club=?",next,reader,club);
    }
}
