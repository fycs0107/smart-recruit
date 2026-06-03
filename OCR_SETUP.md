# OCR Setup (Tess4J + Tesseract)

This project now supports OCR for:

- `JPG/JPEG/PNG` resume images
- image-only PDF resumes (fallback when direct PDF text extraction is insufficient)

## 1) Configure tessdata path

In `src/main/resources/application.properties`:

```properties
resume.ocr.tessdata-path=C:/Program Files/Tesseract-OCR/tessdata
resume.ocr.language=chi_sim+eng
resume.ocr.psm=11
resume.ocr.scale-factor=1.8
```

If `resume.ocr.tessdata-path` is empty, Tess4J tries to use auto-extracted `tessdata`.
`resume.ocr.psm` supports `11` (sparse text) or `4` (single column), default is `11`.
`resume.ocr.scale-factor` is clamped between `1.5` and `2.0`.

## 2) Required traineddata files

Place these files under the configured `tessdata` directory:

- `chi_sim.traineddata`
- `eng.traineddata`

## 3) Runtime flow

`/sys/resume/uploadAndParse` now uses this route:

1. If file is `PDF`, try PDFBox text extraction first.
2. If extracted text is too short, render each PDF page as image and run OCR.
3. If file is `JPG/JPEG/PNG`, run OCR directly.
4. Send extracted text to DeepSeek `deepseek-chat` for structured JSON parsing.
5. Save JSON into `cv_resume`.
