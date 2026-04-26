package org.example;

import com.nandbox.bots.api.Nandbox;
import com.nandbox.bots.api.NandboxClient;
import com.nandbox.bots.api.data.*;
import com.nandbox.bots.api.inmessages.*;
import com.nandbox.bots.api.outmessages.*;
import com.nandbox.bots.api.util.*;
import com.nandbox.bots.api.test.*;

import net.minidev.json.*;
import net.minidev.json.parser.JSONParser;

import org.example.CallbackAdapter;
import java.io.FileInputStream;
import java.io.IOException;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class ExtensionCustomLogic extends CallbackAdapter {
    private Nandbox.Api api;

    private final ProfanityFilter filter = new ProfanityFilter();

    public static void main(String[] args) throws Exception {
        String TOKEN = "";
        Properties properties = new Properties();
        FileInputStream input = null;
        try {
            input = new FileInputStream("token.properties");
            properties.load(input);
            TOKEN = properties.getProperty("Token");
            System.out.println("Token: " + TOKEN);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        NandboxClient client = NandboxClient.get();
        client.connect(TOKEN, new ExtensionCustomLogic());
    }

    @Override
    public void onConnect(Nandbox.Api api) {
        this.api = api;
    }

    @Override
    public void onReceive(IncomingMessage incomingMsg) {
        if (incomingMsg == null || api == null) {
            return;
        }

        String chatId;
        String text;
        String reference;
        String userId;
        String appId;
        Integer chatSettings;

        try {
            if (incomingMsg.getChat() == null || incomingMsg.getChat().getId() == null) {
                return;
            }
            if (incomingMsg.getFrom() == null || incomingMsg.getFrom().getId() == null) {
                return;
            }
            chatId = incomingMsg.getChat().getId();
            text = incomingMsg.getText();
            reference = Utils.getUniqueId();
            userId = incomingMsg.getFrom().getId();
            appId = incomingMsg.getAppId();
            chatSettings = incomingMsg.getChatSettings();
        } catch (Exception e) {
            return;
        }

        if (appId == null || text == null) {
            return;
        }

        if (!filter.isProfane(text)) {
            return;
        }

        String messageId;
        try {
            messageId = incomingMsg.getMessageId();
        } catch (Exception e) {
            messageId = null;
        }

        if (messageId != null) {
            try {
                api.recallMessage(chatId, messageId, userId, reference, appId);
                return;
            } catch (Exception e) {
            }
        }

        try {
            api.sendText(chatId, "A message was removed due to profanity.", reference, null, userId, 0, false, chatSettings, null, null, null, appId);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onReceive(JSONObject obj) {
        if (obj == null) {
            return;
        }
        if (looksLikeChatMessage(obj)) {
            return;
        }
    }

    @Override
    public void onClose() {
    }

    @Override
    public void onError() {
    }

    @Override
    public void onChatMenuCallBack(ChatMenuCallback chatMenuCallback) {
    }

    @Override
    public void onInlineMessageCallback(InlineMessageCallback inlineMsgCallback) {
    }

    @Override
    public void onMessagAckCallback(MessageAck msgAck) {
    }

    @Override
    public void onUserJoinedBot(User user) {
    }

    @Override
    public void onChatMember(ChatMember chatMember) {
    }

    @Override
    public void onChatAdministrators(ChatAdministrators chatAdministrators) {
    }

    @Override
    public void userStartedBot(User user) {
    }

    @Override
    public void onMyProfile(User user) {
    }

    @Override
    public void onProductDetail(ProductItemResponse productItem) {
    }

    @Override
    public void onCollectionProduct(GetProductCollectionResponse collectionProduct) {
    }

    @Override
    public void listCollectionItemResponse(ListCollectionItemResponse collections) {
    }

    @Override
    public void onUserDetails(User user, String appId) {
    }

    @Override
    public void userStoppedBot(User user) {
    }

    @Override
    public void userLeftBot(User user) {
    }

    @Override
    public void permanentUrl(PermanentUrl permenantUrl) {
    }

    @Override
    public void onChatDetails(Chat chat, String appId) {
    }

    @Override
    public void onInlineSearh(InlineSearch inlineSearch) {
    }

    @Override
    public void onBlackListPattern(Pattern pattern) {
    }

    @Override
    public void onWhiteListPattern(Pattern pattern) {
    }

    @Override
    public void onBlackList(BlackList blackList) {
    }

    @Override
    public void onDeleteBlackList(List_ak blackList) {
    }

    @Override
    public void onWhiteList(WhiteList whiteList) {
    }

    @Override
    public void onDeleteWhiteList(List_ak whiteList) {
    }

    @Override
    public void onScheduleMessage(IncomingMessage incomingScheduleMsg) {
    }

    @Override
    public void onWorkflowDetails(WorkflowDetails workflowDetails) {
    }

    @Override
    public void onCreateChat(Chat chat) {
    }

    @Override
    public void onMenuCallBack(MenuCallback menuCallback) {
    }

    private boolean looksLikeChatMessage(JSONObject obj) {
        if (obj.containsKey("chat") && obj.containsKey("from")) {
            return true;
        }
        Object msg = obj.get("message");
        if (msg instanceof JSONObject) {
            JSONObject m = (JSONObject) msg;
            if (m.containsKey("chat") && m.containsKey("from")) {
                return true;
            }
        }
        if (obj.containsKey("text") && obj.containsKey("chat_id")) {
            return true;
        }
        return false;
    }

    private static class ProfanityFilter {
        private final Set<String> profanity;
        private final Map<String, String> leet;

        ProfanityFilter() {
            Set<String> s = new HashSet<String>();
            Collections.addAll(s, new String[] { "fuck", "fucking", "fucker", "fucked", "shit", "shitty", "bullshit", "bitch", "bitches", "asshole",
                    "assholes", "bastard", "bastards", "cunt", "cunts", "dick", "dicks", "pussy", "slut", "sluts", "whore", "whores", "nigger", "nigga",
                    "fag", "faggot", "faggots", "motherfucker", "motherfuckers", "cock", "cocks" });
            profanity = Collections.unmodifiableSet(s);

            Map<String, String> m = new HashMap<String, String>();
            m.put("0", "o");
            m.put("1", "i");
            m.put("!", "i");
            m.put("3", "e");
            m.put("4", "a");
            m.put("@", "a");
            m.put("5", "s");
            m.put("$", "s");
            m.put("7", "t");
            m.put("+", "t");
            leet = Collections.unmodifiableMap(m);
        }

        boolean isProfane(String input) {
            if (input == null) {
                return false;
            }
            String norm = normalize(input);
            if (norm.length() == 0) {
                return false;
            }
            String[] tokens = norm.split(" ");
            for (int i = 0; i < tokens.length; i++) {
                String t = tokens[i];
                if (t.length() == 0) {
                    continue;
                }
                if (profanity.contains(t)) {
                    return true;
                }
                String collapsed = collapseRepeats(t);
                if (profanity.contains(collapsed)) {
                    return true;
                }
                if (containsSubstring(t)) {
                    return true;
                }
            }
            String joined = norm.replace(" ", "");
            if (joined.length() >= 4 && containsSubstring(joined)) {
                return true;
            }
            return false;
        }

        private String normalize(String in) {
            String lower = in.toLowerCase();
            StringBuilder sb = new StringBuilder();
            char last = 0;
            for (int i = 0; i < lower.length(); i++) {
                char c0 = lower.charAt(i);
                String c = String.valueOf(c0);
                String rep = (String) leet.get(c);
                if (rep != null) {
                    c0 = rep.charAt(0);
                }
                if (c0 >= 'a' && c0 <= 'z') {
                    sb.append(c0);
                    last = c0;
                } else {
                    if (last != ' ') {
                        sb.append(' ');
                        last = ' ';
                    }
                }
            }
            String tmp = sb.toString().trim();
            StringBuilder sb2 = new StringBuilder();
            boolean space = false;
            for (int i = 0; i < tmp.length(); i++) {
                char c1 = tmp.charAt(i);
                if (c1 == ' ') {
                    if (!space) {
                        sb2.append(' ');
                        space = true;
                    }
                } else {
                    sb2.append(c1);
                    space = false;
                }
            }
            return sb2.toString().trim();
        }

        private String collapseRepeats(String t) {
            if (t.length() <= 2) {
                return t;
            }
            StringBuilder sb = new StringBuilder();
            char last = 0;
            for (int i = 0; i < t.length(); i++) {
                char c = t.charAt(i);
                if (c != last) {
                    sb.append(c);
                    last = c;
                }
            }
            return sb.toString();
        }

        private boolean containsSubstring(String token) {
            if (token.length() < 4) {
                return false;
            }
            for (java.util.Iterator<String> it = profanity.iterator(); it.hasNext();) {
                String w = it.next();
                if (w.length() >= 4 && token.indexOf(w) >= 0) {
                    return true;
                }
            }
            return false;
        }
    }
}
