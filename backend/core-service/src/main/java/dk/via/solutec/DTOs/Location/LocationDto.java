package dk.via.solutec.DTOs.Location;

import dk.via.solutec.Model.Location;

public record LocationDto(String location, String areaCovered, int projectCount) {

    public static LocationDto from(Location entity) {
        return new LocationDto(entity.getLocation(), entity.getAreaCovered(), 0);
    }
}
