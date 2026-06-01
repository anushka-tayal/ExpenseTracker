# Fetal Lite Monitor Demo

This project is set up as an Android-first demo app for the Fetal Lite Sensor Unit playback scenario.

When the app opens it:

- starts a background Android `Service`
- streams the captured sensor file at `1000 samples/second`
- decodes the 4 channel values on a dedicated `4` thread executor
- processes every sample but publishes every `100th` sample to the UI
- loops the promotional video above the live channel readouts

## Asset Setup

Place the real files here before running the Android app:

- [composeApp/src/androidMain/assets](./composeApp/src/androidMain/assets)

Recommended names:

- `sensor_samples.txt`
- `promo_video.mp4`

The app scans the asset folder automatically, so the exact names can vary as long as:

- the sample file uses one of: `.txt`, `.csv`, `.log`, `.dat`
- the video uses one of: `.mp4`, `.mov`, `.mkv`, `.avi`

## Sample Format

Each sample is treated as:

```text
!<Sample Number MSB><Sample Number LSB><Channel1><Channel2><Channel3><Channel4>
```

Assumptions used by the parser:

- each sample starts with `!`
- the 2 sample number bytes are preserved as raw characters
- each channel is a `6` character hex value
- sample payload length is `27` characters including `!`
- each input line may begin with a timestamp and may contain multiple samples

Example:

```text
!""01487A0245F9022AC6E004EB
```

## Build

```sh
./gradlew :composeApp:assembleDebug
```

## Notes

- If the assets are missing, the app still launches and shows a helpful status message.
- The iOS source set from the original template is still present, but this implementation targets Android UI and Android services.
