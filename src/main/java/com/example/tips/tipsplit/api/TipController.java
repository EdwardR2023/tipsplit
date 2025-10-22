package com.example.tips.tipsplit.api;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.tips.tipsplit.core.TipSystem;
import com.example.tips.tipsplit.core.model.Role;
import com.example.tips.tipsplit.core.model.ShiftEventType;

@RestController
@RequestMapping("/api")
public class TipController {
    private final TipSystem sys;
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("MM/dd/yy HH:mm");
    public TipController(TipSystem sys){ this.sys=sys; }

    @GetMapping("/by-date")
    public ResponseEntity<?> byDate(@RequestParam String date){ return ResponseEntity.ok(sys.reportByDate(date)); }

    // quick admin endpoints
    @PostMapping("/admin/employee")
    public ResponseEntity<?> addEmp(@RequestParam String first, @RequestParam(required=false) String last){
        return ResponseEntity.ok(sys.addEmployee(first,last));
    }
    @PostMapping("/admin/role/{id}")
    public ResponseEntity<?> setRole(@PathVariable long id, @RequestParam Role role){
        sys.setRole(id,role); return ResponseEntity.ok().build();
    }
    @PostMapping("/admin/punch")
    public ResponseEntity<?> punch(@RequestParam long employeeId, @RequestParam String at, @RequestParam ShiftEventType type){
        sys.addShift(employeeId, LocalDateTime.parse(at,TS),type); return ResponseEntity.ok().build();
    }
    @PostMapping("/admin/tip")
    public ResponseEntity<?> tip(@RequestParam String at,@RequestParam int cents,@RequestParam(defaultValue="cc") String source){
        return ResponseEntity.ok(sys.addTip(LocalDateTime.parse(at,TS),cents,source));
    }
}
