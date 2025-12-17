import java.util.*;

interface Notif {
    void cfg(String t);
    boolean send(String u);
}

class EmailNotif implements Notif {
    String txt;
    public void cfg(String t) { txt = t; }
    public boolean send(String u) {
        System.out.println("EMAIL -> " + u);
        System.out.println(txt);
        return true;
    }
}

class SmsNotif implements Notif {
    String txt;
    public void cfg(String t) { txt = t; }
    public boolean send(String u) {
        System.out.println("SMS -> " + u);
        System.out.println(txt);
        return Math.random() > 0.3;
    }
}

class PushNotif implements Notif {
    String txt;
    public void cfg(String t) { txt = t; }
    public boolean send(String u) {
        System.out.println("PUSH -> " + u);
        System.out.println(txt);
        return true;
    }
}

class NotifFactory {
    static Notif make(String t) {
        if (t.equals("email")) return new EmailNotif();
        if (t.equals("sms")) return new SmsNotif();
        return new PushNotif();
    }
}

class Template {
    static String build(String code, Map<String,String> p) {
        String t;
        if (code.equals("FRAUD"))
            t = "ув. клиент, обнаружена подозрительная операция по карте {card}";
        else
            t = "здравствуйте, {name}. ваш баланс обновлен";
        for (String k : p.keySet())
            t = t.replace("{" + k + "}", p.get(k));
        return t;
    }
}

class Log {
    static void ok(String u, String t) {
        System.out.println("лог: отправлено (" + t + ") для " + u);
    }
    static void fail(String u, String t) {
        System.out.println("лог: ошибка (" + t + ") для " + u);
    }
}

class User {
    String name;
    String pref;
    int prio;
    User(String n, String p, int r) {
        name = n; pref = p; prio = r;
    }
}

class NotifService {
    void notify(User u, String event, Map<String,String> p) {
        String type;
        if (u.prio > 7) type = "sms";
        else if (u.pref != null) type = u.pref;
        else type = "push";

        String text = Template.build(event, p);
        Notif n = NotifFactory.make(type);
        n.cfg(text);

        int tries = 3;
        boolean ok = false;
        while (tries-- > 0 && !ok) {
            ok = n.send(u.name);
            if (!ok) Log.fail(u.name, type);
        }
        if (ok) Log.ok(u.name, type);
    }
}

public class Main {
    public static void main(String[] args) {
        NotifService s = new NotifService();

        User u1 = new User("Диля", "email", 3);
        User u2 = new User("Султанчик", "email", 9);
        User u3 = new User("Жеңіс", null, 2);

        Map<String,String> p1 = new HashMap<>();
        p1.put("name", "Диля");

        Map<String,String> p2 = new HashMap<>();
        p2.put("card", "**** 4821");

        System.out.println("========================");
        s.notify(u1, "INFO", p1);
        System.out.println("========================");
        s.notify(u2, "FRAUD", p2);
        System.out.println("========================");
        s.notify(u3, "INFO", p1);
        System.out.println("========================");
    }
}