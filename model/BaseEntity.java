package model;

public abstract class BaseEntity {
    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean setIdAndReturn(int id) {
        setId(id);
        return true;
    }

    public abstract String getDisplayLabel();
}
