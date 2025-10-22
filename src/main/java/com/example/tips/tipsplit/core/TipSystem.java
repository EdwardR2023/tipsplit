package com.example.tips.tipsplit.core;

import com.example.tips.tipsplit.core.model.*;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Component
public class TipSystem {

    private final Map<Long, Employee> employees = new LinkedHashMap<>();
    private final List<ShiftEvent> shifts = new ArrayList<>();
    private final List<TipEvent> tips = new ArrayList<>();
    private final List<Allocation> allocations = new ArrayList<>();
    private final AtomicLong tipSeq = new AtomicLong(1);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM/dd/yy");

    public Employee addEmployee(String first, String last) {
        var e = new Employee(first, last);
        employees.put(e.id, e);
        return e;
    }

    public void setRole(long id, Role role) {
        var e = employees.get(id);
        if (e != null) {
            e.role = role;
        }
    }

    public void addShift(long empId, LocalDateTime at, ShiftEventType type) {
        shifts.add(new ShiftEvent(empId, at.toLocalDate(), at, type));
    }

    public TipEvent addTip(LocalDateTime at, int cents, String source) {
        long id = tipSeq.getAndIncrement();
        var tip = new TipEvent(id, at.toLocalDate(), at, cents, source);
        tips.add(tip);
        allocateLive(tip);
        return tip;
    }

    private void allocateLive(TipEvent tip) {
        List<Employee> eligible = clockedInAt(tip.at).stream()
                .map(employees::get)
                .filter(Objects::nonNull)
                .filter(e -> e.role.weight > 0)
                .sorted(Comparator.comparingLong(e -> e.id))
                .toList();

        if (eligible.isEmpty()) {
            allocations.add(new Allocation(tip.id, null, tip.dayKey, tip.at, tip.cents));
            return;
        }

        int n = eligible.size();
        int base = tip.cents / n;
        int rem = Math.floorMod(tip.cents, n);
        for (int i = 0; i < n; i++) {
            int share = base + (i < rem ? (tip.cents >= 0 ? 1 : -1) : 0);
            allocations.add(new Allocation(tip.id, eligible.get(i).id, tip.dayKey, tip.at, share));
        }
    }

    private Set<Long> clockedInAt(LocalDateTime t) {
        Map<Long, Integer> bal = new HashMap<>();
        for (ShiftEvent s : shifts) {
            if (!s.at.isAfter(t)) {
                bal.merge(s.employeeId, s.type == ShiftEventType.IN ? 1 : -1, Integer::sum);
            }
        }
        return bal.entrySet().stream()
                .filter(e -> e.getValue() != null && e.getValue() > 0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    public Map<String, Object> reportByDate(String mmddyy) {
        LocalDate d = LocalDate.parse(mmddyy, FMT);
        int unalloc = allocations.stream().filter(a -> a.dayKey.equals(d) && a.employeeId == null)
                .mapToInt(a -> a.cents).sum();

        Map<Long, Integer> byEmp = new LinkedHashMap<>();
        allocations.stream().filter(a -> a.dayKey.equals(d) && a.employeeId != null)
                .forEach(a -> byEmp.merge(a.employeeId, a.cents, Integer::sum));

        List<Map<String, Object>> people = new ArrayList<>();
        for (var e : byEmp.entrySet()) {
            var emp = employees.get(e.getKey());
            if (emp == null) {
                continue;
            }
            people.add(Map.of("id", emp.id, "name", emp.fullName(), "role", emp.role.name(), "cents", e.getValue()));
        }

        return Map.of("dayKey", d, "people", people, "unallocatedCents", unalloc);
    }

    private void normalizeShiftEvents() {
        shifts.sort(Comparator.comparing((ShiftEvent s) -> s.at)
                .thenComparing(s -> s.type == ShiftEventType.IN ? 0 : 1));
        var seen = new HashSet<String>();
        shifts.removeIf(s -> !seen.add(s.employeeId + "|" + s.at + "|" + s.type));
    }

    private List<String> shiftWindows(long empId, LocalDate day) {
        var dayEvents = shifts.stream()
                .filter(s -> s.employeeId == empId && s.dayKey.equals(day))
                .sorted(Comparator.comparing(s -> s.at))
                .toList();

        List<String> out = new ArrayList<>();
        LocalDateTime open = null;
        for (var e : dayEvents) {
            if (e.type == ShiftEventType.IN) {
                if (open == null) {
                    open = e.at; 
                }else {
                    out.add(fmtTime(open) + " - " + fmtTime(e.at));
                    open = e.at;
                }
            } else {
                if (open != null) {
                    out.add(fmtTime(open) + " - " + fmtTime(e.at));
                    open = null;
                }
            }
        }
        if (open != null) {
            out.add(fmtTime(open) + " - ?");
        }
        return out;
    }

    private List<String> validateDay(LocalDate day) {
        Map<Long, Integer> bal = new HashMap<>();
        List<String> issues = new ArrayList<>();
        for (var s : shifts.stream()
                .filter(x -> x.dayKey.equals(day))
                .sorted(Comparator.comparing(x -> x.at))
                .toList()) {
            int before = bal.getOrDefault(s.employeeId, 0);
            int after = before + (s.type == ShiftEventType.IN ? 1 : -1);
            if (after < 0) {
                issues.add("Stray OUT: emp=" + s.employeeId + " at " + s.at);
            }
            bal.put(s.employeeId, Math.max(0, after));
        }
        return issues;
    }

    // 🟢 Add this tiny time formatter at the bottom of the file too:
    private String fmtTime(LocalDateTime t) {
        return t.toLocalTime().toString();
    }

}
