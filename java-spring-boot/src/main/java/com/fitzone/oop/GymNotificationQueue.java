package com.fitzone.oop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Demonstrates Singleton Design Pattern + Multithreading (Thread & Runnable)
 * with BlockingQueue for sender-to-receiver gym notifications (BCSOO307 Part A-9 & Part B-5).
 */
public class GymNotificationQueue {

    public static class Message {
        private final int senderId;
        private final int receiverId;
        private final String content;
        private final boolean poisonPill;

        public Message(int senderId, int receiverId, String content) {
            this(senderId, receiverId, content, false);
        }

        private Message(int senderId, int receiverId, String content, boolean poisonPill) {
            this.senderId = senderId;
            this.receiverId = receiverId;
            this.content = content;
            this.poisonPill = poisonPill;
        }

        public static Message end() {
            return new Message(-1, -1, "END", true);
        }

        public int getSenderId() {
            return senderId;
        }

        public int getReceiverId() {
            return receiverId;
        }

        public String getContent() {
            return content;
        }

        public boolean isPoisonPill() {
            return poisonPill;
        }
    }

    private static volatile GymNotificationQueue instance;
    private final BlockingQueue<Message> queue = new LinkedBlockingQueue<>();
    private final Map<Integer, List<Message>> inboxByReceiver = new ConcurrentHashMap<>();

    private GymNotificationQueue() {
    }

    public static GymNotificationQueue getInstance() {
        if (instance == null) {
            synchronized (GymNotificationQueue.class) {
                if (instance == null) {
                    instance = new GymNotificationQueue();
                }
            }
        }
        return instance;
    }

    public void registerReceiver(int receiverId) {
        inboxByReceiver.putIfAbsent(receiverId, Collections.synchronizedList(new ArrayList<>()));
    }

    public boolean isReceiverRegistered(int receiverId) {
        return inboxByReceiver.containsKey(receiverId);
    }

    public void sendMessage(Message msg) throws InterruptedException {
        if (msg.isPoisonPill() || isReceiverRegistered(msg.getReceiverId())) {
            queue.put(msg);
        }
    }

    public Message takeMessage() throws InterruptedException {
        return queue.take();
    }

    public void storeForReceiver(int receiverId, Message msg) {
        List<Message> inbox = inboxByReceiver.get(receiverId);
        if (inbox != null) {
            inbox.add(msg);
        }
    }

    public int getMessageCountForReceiver(int receiverId) {
        List<Message> inbox = inboxByReceiver.get(receiverId);
        return inbox == null ? 0 : inbox.size();
    }

    public void reset() {
        queue.clear();
        inboxByReceiver.clear();
    }

    public static class Sender extends Thread {
        private final int senderId;
        private final int targetReceiverId;
        private final String text;

        public Sender(int senderId, int targetReceiverId, String text) {
            this.senderId = senderId;
            this.targetReceiverId = targetReceiverId;
            this.text = text;
        }

        @Override
        public void run() {
            try {
                GymNotificationQueue.getInstance().sendMessage(new Message(senderId, targetReceiverId, text));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static class Receiver implements Runnable {
        private final int receiverId;

        public Receiver(int receiverId) {
            this.receiverId = receiverId;
            GymNotificationQueue.getInstance().registerReceiver(receiverId);
        }

        @Override
        public void run() {
            GymNotificationQueue mq = GymNotificationQueue.getInstance();
            try {
                while (true) {
                    Message msg = mq.takeMessage();
                    if (msg.isPoisonPill()) {
                        mq.sendMessage(Message.end());
                        break;
                    }
                    if (msg.getReceiverId() == receiverId) {
                        mq.storeForReceiver(receiverId, msg);
                    } else {
                        // Re-queue message meant for another registered receiver
                        mq.sendMessage(msg);
                        Thread.sleep(10);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
