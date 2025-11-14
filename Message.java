import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum MessageType {
        TEXT, FILE, SYSTEM, USER_JOIN, USER_LEAVE
    }

    private String sender;
    private String content;
    private MessageType type;
    private LocalDateTime timestamp;
    private String fileName;
    private byte[] fileData;

    public Message(String sender, String content, MessageType type) {
        this.sender = sender;
        this.content = content;
        this.type = type;
        this.timestamp = LocalDateTime.now();
    }

    public Message(String sender, String fileName, byte[] fileData) {
        this.sender = sender;
        this.fileName = fileName;
        this.fileData = fileData;
        this.type = MessageType.FILE;
        this.timestamp = LocalDateTime.now();
        this.content = "Sent file: " + fileName;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public String getFormattedTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }

    @Override
    public String toString() {
        if (type == MessageType.SYSTEM || type == MessageType.USER_JOIN || type == MessageType.USER_LEAVE) {
            return "[" + getFormattedTimestamp() + "] " + content;
        } else if (type == MessageType.FILE) {
            return "[" + getFormattedTimestamp() + "] " + sender + ": " + content +
                   " (" + (fileData != null ? fileData.length : 0) + " bytes)";
        } else {
            return "[" + getFormattedTimestamp() + "] " + sender + ": " + content;
        }
    }
}
