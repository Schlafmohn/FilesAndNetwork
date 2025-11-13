package model;

public record MetroStation(String name, String lineNumber, boolean hasConnection) {
    @Override
    public String toString() {
        return "MetroStation{" +
                "name='" + name + '\'' +
                ", lineNumber='" + lineNumber + '\'' +
                ", hasConnection=" + hasConnection +
                '}';
    }
}
