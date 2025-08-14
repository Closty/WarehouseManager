import org.apache.commons.codec.binary.StringUtils;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.regex;


public class TelegramBot extends TelegramLongPollingBot {


    private static final String botToken = "botToken";
    private static final String botUserName = "examplebot";
    private static final HashMap<Integer, Integer> hashmap = new HashMap<>();




    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userSend = update.getMessage().getText();
            System.out.println(userSend);
            long userId = update.getMessage().getFrom().getId();//TODO 未增加权限系统，只有指定用户可以使用
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getUserName();
            if (userSend.startsWith("/add")) {
                System.out.println("create things");
                String[] userSendArray = userSend.split(" ");
                String name = userSendArray[1];
                System.out.println(name);
                SendMessage message = new SendMessage();
                message.setChatId(update.getMessage().getChatId());
                int className = name.split("@", -1).length;//The number of counts @ + 1 (or level 1 if none) to determine class level
                message.setText(MongoDb.createThing(className, name));
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }


            if (userSend.startsWith("/rename")){
                System.out.println("rename thing");
                String[] userSendArray = userSend.split(" ");
                String name = userSendArray[1];
                String changeName = userSendArray[2];
                SendMessage message = new SendMessage();
                message.setChatId(update.getMessage().getChatId());
                message.setText(MongoDb.renameThing(name,changeName));
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }



            if (userSend.startsWith("/delete")){
                System.out.println("delete thing");
                String[] userSendArray = userSend.split(" ");
                String name = userSendArray[1];
                System.out.println(name);
                SendMessage message = new SendMessage();
                message.setChatId(update.getMessage().getChatId());
                int className = name.split("@", -1).length;//The number of counts @ + 1 (or level 1 if none) to determine class level
                if (!MongoDb.isCategoryExist(name)) {
                    message.setText(name + "does not exist, cannot be deleted!");
                    try {
                        execute(message);
                    } catch (TelegramApiException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    ArrayList<Thing> Things = new ArrayList<>();
                    MongoDb.collection.find(regex("name", name)).into(Things);
                    StringBuilder stringBuilder = new StringBuilder("The following results will be deleted: \n");
                    for (Thing thing : Things){
                        stringBuilder.append(thing.name).append("\n");
                    }
                    stringBuilder.append("Are you sure to delete all these things?");
                    message.setText(stringBuilder.toString());
                    InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
                    List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
                    List<InlineKeyboardButton> rowInline = new ArrayList<>();
                    InlineKeyboardButton s = new InlineKeyboardButton();
                    InlineKeyboardButton r = new InlineKeyboardButton();
                    s.setText("Cancel");
                    r.setText("Confirm");
                    s.setCallbackData("cancelDelete" + name);
                    r.setCallbackData("confirmDelete" + name);
                    rowInline.add(s);
                    rowInline.add(r);
                    rowsInline.add(rowInline);
                    markupInline.setKeyboard(rowsInline);
                    message.setReplyMarkup(markupInline);
                    try {
                        execute(message);
                    } catch (TelegramApiException e) {
                        throw new RuntimeException(e);
                    }
                }
            }


            if (userSend.contains("/excel")) {//generate excel
                System.out.println("prepare to generate excel and send to the user");
                SendMessage message = new SendMessage();
                message.setChatId(update.getMessage().getChatId());
                message.setText("Wait a minute, am generating...");
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
                SendDocument sendDocumentRequest = new SendDocument();
                sendDocumentRequest.setChatId(chatId);
                Excel e = new Excel(MongoDb.SearchThingsByClassName(3));
                InputFile save;
                save = new InputFile(e.export());
                sendDocumentRequest.setDocument(save);
                try {
                    execute(sendDocumentRequest);
                } catch (TelegramApiException x) {
                    throw new RuntimeException(x);
                }
            }


            if (userSend.contains("/less")){//list less certain quantity
                int quantity;
                if (userSend.equals("/less")){
                    quantity = 5;
                }else{
                    String[] userSendArray = userSend.split(" ");
                    quantity = Integer.parseInt(userSendArray[1]);
                }

                ArrayList<Thing> things = MongoDb.SearchThingsByQuantity(quantity);
                SendMessage message = new SendMessage();
                message.setChatId(chatId);
                message.setText("The amount of things less than " + quantity +" are: ");
                InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
                List<List<InlineKeyboardButton>> rowsInlines = new ArrayList<>();
                for (Thing thing:things) {
                    List<InlineKeyboardButton> rowInline = new ArrayList<>();
                    InlineKeyboardButton k = new InlineKeyboardButton();
                    k.setText(thing.name + "@" + thing.quantity);
                    k.setCallbackData("GoTo" + thing.name);
                    rowInline.add(k);
                    rowsInlines.add(rowInline);
                }
                markupInline.setKeyboard(rowsInlines);
                message.setReplyMarkup(markupInline);
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }

            if (userSend.equals("/list")){
                ArrayList<Thing> things = MongoDb.SearchThingsByClassName(1);
                SendMessage message = new SendMessage();
                message.setChatId(chatId);
                message.setText("Please select from below: ");
                InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
                List<List<InlineKeyboardButton>> rowsInlines = new ArrayList<>();
                for (Thing thing:things) {
                    List<InlineKeyboardButton> rowInline = new ArrayList<>();
                    InlineKeyboardButton k = new InlineKeyboardButton();
                    k.setText(thing.name);
                    k.setCallbackData("GoTo" + thing.name);
                    rowInline.add(k);
                    rowsInlines.add(rowInline);
                }
                markupInline.setKeyboard(rowsInlines);
                message.setReplyMarkup(markupInline);
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }

            if (userSend.startsWith("@")){
                String search = userSend.substring(1);
                ArrayList<Thing> things = MongoDb.SearchThingsByName(search);
                SendMessage message = new SendMessage();
                message.setChatId(chatId);
                message.setText("The search results are as follows: ");//TODO 如何根据size决定按钮数量
                InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
                List<List<InlineKeyboardButton>> rowsInlines = new ArrayList<>();
                for (Thing thing:things) {
                    List<InlineKeyboardButton> rowInline = new ArrayList<>();
                    InlineKeyboardButton k = new InlineKeyboardButton();
                    k.setText(thing.name);
                    k.setCallbackData("GoTo" + thing.name);
                    rowInline.add(k);
                    rowsInlines.add(rowInline);
                }
                markupInline.setKeyboard(rowsInlines);
                message.setReplyMarkup(markupInline);
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }





        }


        if (update.hasCallbackQuery()) {
            long userId = update.getCallbackQuery().getFrom().getId();
            System.out.println(510);
//            String call_id = update.getCallbackQuery().getId();
            String call_data = update.getCallbackQuery().getData();
            update.getCallbackQuery().getMessage();
            int message_id = update.getCallbackQuery().getMessage().getMessageId();
            long chat_id = update.getCallbackQuery().getMessage().getChatId();
            if (call_data.contains(("GoOne"))) {//页数回调
                ArrayList<Thing> things = MongoDb.SearchThingsByClassName(1);//模糊搜索带@符号
                EditMessageText new_message = new EditMessageText();
                new_message.setText("Please select from below: ");
                new_message.setChatId(chat_id);
                new_message.setMessageId(message_id);
                InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
                List<List<InlineKeyboardButton>> rowsInlines = new ArrayList<>();
                for (Thing thing : things) {
                    List<InlineKeyboardButton> rowInline = new ArrayList<>();
                    InlineKeyboardButton k = new InlineKeyboardButton();
                    k.setText(thing.name);
                    k.setCallbackData("GoTo" + thing.name);
                    rowInline.add(k);
                    rowsInlines.add(rowInline);
                }
                markupInline.setKeyboard(rowsInlines);
                new_message.setReplyMarkup(markupInline);
                try {
                    execute(new_message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }
            if (call_data.contains(("confirmDelete"))) {
                EditMessageText new_message = new EditMessageText();
                String name = call_data.substring(13);
                new_message.setChatId(chat_id);
                new_message.setMessageId(message_id);
                new_message.setText(MongoDb.deleteThing(name));
                try {
                    execute(new_message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            } else if (call_data.contains("cancelDelete")){
                EditMessageText new_message = new EditMessageText();
                new_message.setChatId(chat_id);
                new_message.setMessageId(message_id);
                new_message.setText("Canceled!");
                try {
                    execute(new_message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }


            if (call_data.contains(("YesC"))) {
                String parentName = call_data.substring(4);
                MongoDb.updateItemQuality(parentName, hashmap.get(message_id));
                hashmap.replace(message_id, 0);
                Thing a = MongoDb.SearchThingsByNameAndClassName(parentName, 3).get(0);
                int number = a.quantity;
                EditMessageText new_message = new EditMessageText();
                new_message.setChatId(chat_id);
                new_message.setMessageId(message_id);
                int wantNumber = 0;
                hashmap.put(message_id, wantNumber);
                if (wantNumber == 0) {
                    new_message.setText(parentName
                            + "\n\nAmount：" + number
                    );
                } else if (wantNumber > 0) {
                    new_message.setText(parentName
                            + "\n\nAmount：" + number
                            + "+" + wantNumber
                            + "=" + (number + wantNumber)
                    );
                } else
                    new_message.setText(parentName
                            + "\n\nAmount：" + number
                            + wantNumber
                            + "=" + (number + wantNumber)
                    );
                System.out.println(parentName.substring(0, parentName.lastIndexOf("@")));

                setItemButtons(new_message, parentName.substring(0, parentName.lastIndexOf("@")), parentName);

                try {
                    execute(new_message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }


                throw new RuntimeException();









            }




            if (call_data.contains(("CNum"))) {
                System.out.println("CNum啦啊啦");
                int wantNumber = hashmap.get(message_id) + Integer.parseInt(call_data.substring(5, call_data.indexOf("i")));//去掉"CNum"四个字
                hashmap.replace(message_id, wantNumber);
                System.out.println("改后的数字是" + wantNumber);
                String parentName = call_data.substring(call_data.indexOf("i") + 1);
                Thing a = MongoDb.SearchThingsByNameAndClassName(parentName, 3).get(0);
                int number = a.quantity;
                System.out.println("hello");
                EditMessageText new_message = new EditMessageText();
                new_message.setChatId(chat_id);
                new_message.setMessageId(message_id);
                hashmap.put(message_id, wantNumber);
                int updateNumber = number + wantNumber;

                if (wantNumber == 0) {
                    new_message.setText(parentName
                            + "\n\nAmount：" + number
                    );
                } else if (wantNumber > 0) {
                    new_message.setText(parentName
                            + "\n\nAmount：" + number
                            + "+" + wantNumber
                            + "=" + (updateNumber)
                    );
                } else
                    new_message.setText(parentName
                            + "\n\nAmount：" + number
                            + wantNumber
                            + "=" + (updateNumber)
                    );
                System.out.println(parentName.substring(0, parentName.lastIndexOf("@")));

                setItemButtons(new_message, parentName.substring(0, parentName.lastIndexOf("@")), parentName);

                try {
                    execute(new_message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }


                throw new RuntimeException();

            }



            if (call_data.contains(("GoTo"))) {//页数回调
                String parentName = call_data.substring(4);//去掉"GoTo"四个字
                int className = parentName.split("@", -1).length;
                if (className == 3) {//如果点击物品则
                    Thing a = MongoDb.SearchThingsByNameAndClassName(parentName, 3).get(0);
                    int number = a.quantity;
                    System.out.println("hello");
                    EditMessageText new_message = new EditMessageText();
                    new_message.setChatId(chat_id);
                    new_message.setMessageId(message_id);
                    int wantNumber = 0;
                    hashmap.put(message_id, wantNumber);

                    if (wantNumber == 0) {
                        new_message.setText(parentName
                                + "\n\nAmount：" + number
                        );
                    } else if (wantNumber > 0) {
                        new_message.setText(parentName
                                + "\n\nAmount：" + number
                                + "+" + wantNumber
                                + "=" + (number + wantNumber)
                        );
                    } else
                        new_message.setText(parentName
                                + "\n\nAmount：" + number
                                + wantNumber
                                + "=" + (number + wantNumber)
                        );
                    System.out.println(parentName.substring(0, parentName.lastIndexOf("@")));

                    setItemButtons(new_message, parentName.substring(0, parentName.lastIndexOf("@")), parentName);

                    try {
                        execute(new_message);
                    } catch (TelegramApiException e) {
                        throw new RuntimeException(e);
                    }


                    throw new RuntimeException();
                }



                String name = parentName + "@";
                System.out.println(name);
                ArrayList<Thing> things = MongoDb.SearchThingsByNameAndClassName(name, className+1);
                EditMessageText new_message = new EditMessageText();
                new_message.setText(name);
                new_message.setChatId(chat_id);
                new_message.setMessageId(message_id);
                InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
                List<List<InlineKeyboardButton>> rowsInlines = new ArrayList<>();
                for (Thing thing:things) {//Back last level
                    List<InlineKeyboardButton> rowInline = new ArrayList<>();
                    InlineKeyboardButton k = new InlineKeyboardButton();

                    if (thing.className == 3){
                        k.setText(thing.name + "@" + thing.quantity);
                    }
                    else k.setText(thing.name);
                    k.setCallbackData("GoTo" + thing.name);
                    rowInline.add(k);
                    rowsInlines.add(rowInline);
                }
                List<InlineKeyboardButton> rowInline = new ArrayList<>();
                InlineKeyboardButton k = new InlineKeyboardButton();
                if (className == 1) {//Back Button
                    k.setCallbackData("GoOne");
                } else if(className == 2){
                    k.setCallbackData("GoTo" + name.substring(0, name.indexOf("@")));
                }
//                else if(className == 3) {
//                    k.setCallbackData("GoTo" + name.substring(0, name.indexOf("@", name.indexOf("@"))));
//                }
//                else if(className == 4) {
//                    k.setCallbackData("GoTo" + name.substring(0, name.indexOf("@", name.indexOf("@", name.indexOf("@")))));
//                }
                k.setText("Back");
                rowInline.add(k);
                rowsInlines.add(rowInline);
                markupInline.setKeyboard(rowsInlines);
                new_message.setReplyMarkup(markupInline);
                try {
                    execute(new_message);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }

            }



        }
    }


    public void setItemButtons(EditMessageText message, String backName, String parentName){
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        List<InlineKeyboardButton> rowInline = new ArrayList<>();
        InlineKeyboardButton s = new InlineKeyboardButton();
        InlineKeyboardButton d = new InlineKeyboardButton();
        s.setText("-1");
        d.setText("+1");
        s.setCallbackData("CNumc" + -1 + "i" + parentName);
        d.setCallbackData("CNumc" + 1 + "i" + parentName);
        rowInline.add(s);
        rowInline.add(d);
        rowsInline.add(rowInline);
        markupInline.setKeyboard(rowsInline);

        List<InlineKeyboardButton> rowInline1 = new ArrayList<>();
        InlineKeyboardButton s1 = new InlineKeyboardButton();
        InlineKeyboardButton d2 = new InlineKeyboardButton();
        s1.setText("-5");
        d2.setText("+5");
        s1.setCallbackData("CNumc" + -5 + "i" + parentName);
        d2.setCallbackData("CNumc" + 5 + "i" + parentName);
        rowInline1.add(s1);
        rowInline1.add(d2);
        rowsInline.add(rowInline1);

        List<InlineKeyboardButton> rowInline3 = new ArrayList<>();
        InlineKeyboardButton k1 = new InlineKeyboardButton();
        k1.setText("Confirm");
        k1.setCallbackData("YesC" + parentName);
        rowInline3.add(k1);
        rowsInline.add(rowInline3);

        List<InlineKeyboardButton> rowInline2 = new ArrayList<>();
        InlineKeyboardButton k2 = new InlineKeyboardButton();
        k2.setText("Cancel");
        k2.setCallbackData("GoTo" + backName);
        rowInline2.add(k2);
        rowsInline.add(rowInline2);
        message.setReplyMarkup(markupInline);
    }



    @Override
    public String getBotUsername() {
        return botUserName;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }



}