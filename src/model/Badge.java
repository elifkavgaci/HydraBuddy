package model;

import java.util.Objects;

public class Badge {
    private final String name;
    private final String description;
    private final String image;

    public Badge(String name, String description, String image) {
        this.name = Objects.requireNonNull(name, "Badge name cannot be null.");
        this.description = (description != null) ? description : "";
        this.image = (image != null) ? image : "";
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Badge badge = (Badge) o;
        return name.equalsIgnoreCase(badge.name);
    }
}
