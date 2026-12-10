package com.nguyenduchoc.bt9.examples;


import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "managed_videos")
public class ManagedVideo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Nationalized @Column(nullable = false, length = 150)
    private String title;
    @Nationalized @Column(length = 500)
    private String description;
    @Column(nullable = false, length = 70)
    private String filename;
    @Column(nullable = false)
    private boolean bundled;

    protected ManagedVideo() {
    }

    ManagedVideo(String title, String description, String filename, boolean bundled) {
        update(title, description);
        useFile(filename, bundled);
    }

    void update(String title, String description) {
        this.title = title.strip();
        this.description = description;
    }

    void useFile(String filename, boolean bundled) {
        this.filename = filename;
        this.bundled = bundled;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getFilename() { return filename; }
    public boolean isBundled() { return bundled; }
}
