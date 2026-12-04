package dk.via.solutec.DTOs.Location;

import dk.via.solutec.Model.Location;

public record LocationDto(String location, int projectCount) {

    public static LocationDto from(Location entity) {
        return new LocationDto(entity.getLocation(), 0);
    }
}
