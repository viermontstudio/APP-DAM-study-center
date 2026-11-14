package model;

public class UnitInfo {
    private String id;
    private String title;
    private String file;

    public UnitInfo(){
    }

    public UnitInfo(String id, String title, String file){
        this.id = id;
        this.title = title;
        this.file = file;
    }

    public String getId() {return id;}
    public String getTitle() {return title;}
    public String getFile() {return file;}
}