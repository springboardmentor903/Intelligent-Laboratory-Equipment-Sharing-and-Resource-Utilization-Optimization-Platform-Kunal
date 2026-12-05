package com.labresource.platform;

import com.labresource.platform.resource.entity.Resource;
import com.labresource.platform.resource.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ResourceSearchService {

    private final ResourceRepository resourceRepository;

    public ResourceSearchService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    private List<Resource> getActiveResources() {
        return resourceRepository.findAll()
                .stream()
                .filter(resource ->
                        Boolean.TRUE.equals(resource.getIsActive()))
                .toList();
    }

    private ResourceSearchDocument toSearchDocument(Resource resource) {
        return new ResourceSearchDocument(
                String.valueOf(resource.getId()),
                resource.getName(),
                resource.getCategory(),
                resource.getDescription(),
                resource.getLocation(),
                resource.getStatus()
        );
    }

    public long countActiveResources() {
        return getActiveResources().size();
    }

    public List<ResourceSearchDocument> searchByName(String name) {
        return getActiveResources()
                .stream()
                .filter(resource ->
                        resource.getName() != null &&
                                resource.getName().toLowerCase()
                                        .contains(name.trim().toLowerCase()))
                .map(this::toSearchDocument)
                .toList();
    }

    public List<ResourceSearchDocument> searchByCategory(String category) {
        return getActiveResources()
                .stream()
                .filter(resource ->
                        resource.getCategory() != null &&
                                resource.getCategory().equalsIgnoreCase(category.trim()))
                .map(this::toSearchDocument)
                .toList();
    }

    public List<ResourceSearchDocument> searchByLocation(String location) {
        return getActiveResources()
                .stream()
                .filter(resource ->
                        resource.getLocation() != null &&
                                resource.getLocation().toLowerCase()
                                        .contains(location.trim().toLowerCase()))
                .map(this::toSearchDocument)
                .toList();
    }
}