package foodtube.com.backend.videos;

import net.tylerwade.springbootvideostreaming.model.Range;

public class RangeParser {

	public static Range parseRangeHeader(String rangeHeader) {
		if (rangeHeader == null || !rangeHeader.contains("=")) {
			return new Range(0L, null);
		}

		String[] parts = rangeHeader.split("=", 2);
		String[] rangeValues = parts[1].split("-", 2);

		Long start = parseLongOrNull(rangeValues[0]);
		Long end = (rangeValues.length > 1) ? parseLongOrNull(rangeValues[1]) : null;

		return new Range(start != null ? start : 0L, end);
	}

	private static Long parseLongOrNull(String value) {
		try {
			return (value == null || value.isBlank()) ? null : Long.parseLong(value.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

}