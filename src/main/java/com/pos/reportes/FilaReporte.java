package com.pos.reportes;

public class FilaReporte {
    private String col1;
    private String col2;
    private String col3;
    private String col4;
    private String col5;

    public FilaReporte(String col1, String col2, String col3, String col4, String col5) {
        this.col1 = col1 == null ? "" : col1;
        this.col2 = col2 == null ? "" : col2;
        this.col3 = col3 == null ? "" : col3;
        this.col4 = col4 == null ? "" : col4;
        this.col5 = col5 == null ? "" : col5;
    }

    public String getCol1() { return col1; }
    public String getCol2() { return col2; }
    public String getCol3() { return col3; }
    public String getCol4() { return col4; }
    public String getCol5() { return col5; }
}