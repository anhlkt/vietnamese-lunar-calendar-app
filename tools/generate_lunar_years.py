"""Regenerate the offline calendar with Python and astronomy-engine==2.1.19."""
from bisect import bisect_right
from datetime import timedelta
from pathlib import Path

from astronomy import SearchMoonPhase, Seasons, SunPosition, Time


def civil_day(instant):
    return (instant.Utc() + timedelta(hours=7)).date()


def sector_at_midnight(day):
    midnight = Time.Make(day.year, day.month, day.day, 0, 0, 0).AddDays(-7 / 24)
    return int(SunPosition(midnight).elon // 30)


def generate():
    starts = []
    instant = Time.Make(1898, 10, 1, 0, 0, 0)
    while civil_day(instant).year < 2103:
        instant = SearchMoonPhase(0, instant, 35)
        starts.append(civil_day(instant))
        instant = instant.AddDays(25)

    years = {}
    for year in range(1898, 2102):
        first, last = [
            bisect_right(starts, civil_day(Seasons(y).dec_solstice)) - 1
            for y in (year, year + 1)
        ]
        leap = None
        if last - first == 13:
            leap = next(i for i in range(first + 1, last)
                        if sector_at_midnight(starts[i]) == sector_at_midnight(starts[i + 1]))
        month, lunar_year = 11, year
        for i in range(first, last):
            if i > first and i != leap:
                month = month % 12 + 1
                if month == 1:
                    lunar_year += 1
            start, lengths = years.setdefault(lunar_year, (starts[i], []))
            length = (starts[i + 1] - starts[i]).days
            assert length in (29, 30)
            lengths.append(-length if i == leap else length)
    return "".join(f"{year},{start},{','.join(map(str, lengths))}\n"
                   for year, (start, lengths) in years.items() if 1899 <= year <= 2100)


if __name__ == "__main__":
    path = Path(__file__).resolve().parents[1] / "core/calendar/src/main/resources/vn/lich/calendar/lunar-years.csv"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(generate(), encoding="ascii")
