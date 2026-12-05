package org.example.stores;

public class ValutEntry {
    private long id;
    private String title;
    private String username;
    private String password;
    private String url;
    private String note;
    private long createdAt;
    private long updatedAt;

    public ValutEntry(String title,String username,String password) {
        this.title=title;
        this.username=username;

        this.password=password;

    }
    public ValutEntry()
    {

    }
    public ValutEntry(long id,String title,String username,String url,String note,long createdAt,long updatedAt) {
        this.id=id;
        this.title=title;
        this.username=username;

        this.url=url;
        this.note=note;
        this.createdAt=createdAt;
        this.updatedAt=updatedAt;
    }



    public ValutEntry(String title,String username,String url,String note,long createdAt,long updatedAt) {
        this.title=title;
        this.username=username;

        this.url=url;
        this.note=note;
        this.createdAt=createdAt;
        this.updatedAt=updatedAt;
    }



    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }




    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getNote() {
        return note;
    }
    public String getPassword() {
        return password;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
