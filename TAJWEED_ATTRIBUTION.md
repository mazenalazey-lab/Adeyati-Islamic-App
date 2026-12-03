# Tajweed data attribution

The verse-level Tajweed annotations are derived from **Tajweed annotations for the Qur'an (riwayat Hafs)** by Collin Fair (`cpfair/quran-tajweed`), distributed under **Creative Commons Attribution 4.0 International (CC BY 4.0)**.

- Upstream project: https://github.com/cpfair/quran-tajweed
- Source data lineage and Tanzil Uthmani 1.1 offset adjustment: https://openquran.pro/attribution
- Source JSON: https://raw.githubusercontent.com/cpfair/quran-tajweed/496f71cd191da00fa2a37ded79dbbddb033bb0ad/output/tajweed.hafs.uthmani-pause-sajdah.json
- License: https://creativecommons.org/licenses/by/4.0/

The upstream annotation offsets include the basmala in the first ayah of each surah where a basmala is present. In this application, the basmala is stored separately from the ayah text. Therefore, for the first ayah of each surah except Al-Fatihah (1) and At-Tawbah (9), 39 Unicode codepoints are subtracted from each annotation offset. The normalized offsets are validated against the exact ayah strings in `app/src/main/assets/quran.json`.

The annotation rules and spans are retained; only the offset coordinate origin is normalized for this application's data model. This is a technical coordinate adjustment, not a change to Qur'anic text or a claim of independent scholarly review. Please report any annotation issue before using the colors as a recitation authority.
