package com.smms.smms_backend.material;

import com.smms.smms_backend.storage.FileStorageService;
import com.smms.smms_backend.storage.FileStorageService.StoredFile;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/materials")
@CrossOrigin // allow front-end to call from browser
public class MaterialController {

    private final MaterialRepository repo;
    private final FileStorageService storage;

    public MaterialController(MaterialRepository repo, FileStorageService storage) {
        this.repo = repo;
        this.storage = storage;
    }

    // POST /api/materials (multipart/form-data)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Material> upload(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String subject,
            @RequestParam String uploadedBy,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        StoredFile stored = storage.store(file);

        Material m = new Material();
        m.setTitle(title);
        m.setDescription(description);
        m.setSubject(subject);
        m.setUploadedBy(uploadedBy);
        m.setUploadDate(LocalDateTime.now());

        m.setFileName(stored.getSavedName());
        m.setOriginalName(stored.getOriginalName());
        m.setFileType(stored.getContentType());
        m.setFileSize(stored.getSize());
        m.setFilePath(stored.getRelativePath());

        Material saved = repo.save(m);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET /api/materials?approved=true&subject=math&q=algebra
    @GetMapping
    public List<Material> list(
            @RequestParam(required = false) Boolean approved,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false, name = "q") String query
    ) {
        if (query != null && !query.isBlank()) {
            return repo.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
        }
        if (subject != null && approved != null) {
            return repo.findBySubjectIgnoreCaseAndApproved(subject, approved);
        }
        if (approved != null) {
            return repo.findByApproved(approved);
        }
        return repo.findAll();
    }

    // GET /api/materials/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Material> get(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // GET /api/materials/{id}/download
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Optional<Material> opt = repo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Material m = opt.get();
        Resource file = storage.loadAsResource(m.getFileName());
        if (!file.exists()) return ResponseEntity.notFound().build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(m.getOriginalName()).build());
        if (m.getFileType() != null) {
            headers.setContentType(MediaType.parseMediaType(m.getFileType()));
        }

        return new ResponseEntity<>(file, headers, HttpStatus.OK);
    }

    // PATCH /api/materials/{id}/approve?value=true
    @PatchMapping("/{id}/approve")
    public ResponseEntity<Material> approve(@PathVariable Long id, @RequestParam boolean value) {
        return repo.findById(id).map(m -> {
            m.setApproved(value);
            return ResponseEntity.ok(repo.save(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/materials/{id} (update metadata only)
    @PutMapping("/{id}")
    public ResponseEntity<Material> update(
            @PathVariable Long id,
            @RequestBody Material incoming
    ) {
        return repo.findById(id).map(m -> {
            m.setTitle(incoming.getTitle());
            m.setDescription(incoming.getDescription());
            m.setSubject(incoming.getSubject());
            m.setUploadedBy(incoming.getUploadedBy());
            m.setApproved(incoming.isApproved());
            return ResponseEntity.ok(repo.save(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/materials/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return repo.findById(id)
                .<ResponseEntity<Void>>map(m -> {
                    storage.delete(m.getFileName());
                    repo.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());

    }
}
