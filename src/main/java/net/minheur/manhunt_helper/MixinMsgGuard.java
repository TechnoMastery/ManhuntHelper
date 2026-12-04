package net.minheur.manhunt_helper;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

public final class MixinMsgGuard {
    public static final ThreadLocal<Deque<UUID>> SKIP_PLAYERS =
            ThreadLocal.withInitial(ArrayDeque::new);
}
