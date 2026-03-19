package controller;

import domain.Message;
import domain.User;
import service.MessageService;
import utils.events.MessageChangeEvent;
import utils.observer.Observer;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.Collections;
import java.util.Comparator;

public class ChatController implements Observer<MessageChangeEvent> {

    @FXML private ListView<Message> listMessages;
    @FXML private TextArea txtMessage;
    @FXML private Label lblChatPartner;

    // UI pentru Reply
    @FXML private HBox boxReply;
    @FXML private Label lblReplyText;

    private MessageService messageService;
    private User currentUser;
    private User chatPartner;

    private ObservableList<Message> modelMessages = FXCollections.observableArrayList();
    private Message replyMessage = null;

    public void setService(MessageService service, User current, User partner) {
        this.messageService = service;
        this.currentUser = current;
        this.chatPartner = partner;

        if (lblChatPartner != null) {
            lblChatPartner.setText("Conversatie cu: " + chatPartner.getUsername());
        }

        listMessages.setItems(modelMessages);

        listMessages.setCellFactory(param -> new ListCell<Message>() {
            @Override
            protected void updateItem(Message item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatMessage(item));
                }
            }
        });

        listMessages.setOnMouseClicked(event -> {
            Message selected = listMessages.getSelectionModel().getSelectedItem();
            if (selected != null) {
                handlePrepareReplyInternal(selected);
            }
        });

        service.addObserver(this);
        loadMessages();
    }

    private void loadMessages() {
        modelMessages.clear();
        var messages = messageService.getConversation(currentUser.getId(), chatPartner.getId());
        messages.sort(Comparator.comparing(Message::getData));
        modelMessages.setAll(messages);
        scrollToBottom();
    }

    @Override
    public void update(MessageChangeEvent messageChangeEvent) {
        Platform.runLater(() -> {
            Message msg = messageChangeEvent.getData();
            boolean isFromPartner = msg.getFrom().getId().equals(chatPartner.getId());
            boolean isFromMe = msg.getFrom().getId().equals(currentUser.getId());
            boolean isToMe = msg.getTo().stream().anyMatch(u -> u.getId().equals(currentUser.getId()));
            boolean isToPartner = msg.getTo().stream().anyMatch(u -> u.getId().equals(chatPartner.getId()));

            if ((isFromPartner && isToMe) || (isFromMe && isToPartner)) {
                modelMessages.add(msg);
                scrollToBottom();
            }
        });
    }

    @FXML
    private void handleSend() {
        String text = txtMessage.getText();
        if (text == null || text.trim().isEmpty()) return;

        Long replyId = (replyMessage != null) ? replyMessage.getId() : null;

        try {
            messageService.sendMessage(currentUser.getId(), Collections.singletonList(chatPartner.getId()), text, replyId);
            txtMessage.clear();
            cancelReply();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Nu s-a putut trimite mesajul: " + e.getMessage()).show();
        }
    }

    @FXML
    private void handlePrepareReply() {
        Message selected = listMessages.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handlePrepareReplyInternal(selected);
        } else {
            new Alert(Alert.AlertType.WARNING, "Selectează un mesaj din listă pentru a răspunde!").show();
        }
    }

    private void handlePrepareReplyInternal(Message message) {
        this.replyMessage = message;
        if (boxReply != null && lblReplyText != null) {
            boxReply.setVisible(true);
            boxReply.setManaged(true);
            String msgPreview = message.getMessage().length() > 20 ?
                    message.getMessage().substring(0, 20) + "..." :
                    message.getMessage();
            lblReplyText.setText(msgPreview);
        }
    }

    @FXML
    private void cancelReply() {
        this.replyMessage = null;
        if (boxReply != null) {
            boxReply.setVisible(false);
            boxReply.setManaged(false);
        }
        listMessages.getSelectionModel().clearSelection();
    }

    private String formatMessage(Message m) {
        String prefix = m.getFrom().getId().equals(currentUser.getId()) ? "Eu" : chatPartner.getUsername();
        String text = prefix + ": " + m.getMessage();
        if (m.getReply() != null) {
            text += " (Reply: " + m.getReply().getMessage() + ")";
        }
        return text;
    }

    private void scrollToBottom() {
        if (!modelMessages.isEmpty()) {
            listMessages.scrollTo(modelMessages.size() - 1);
        }
    }
}