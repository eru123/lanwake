import { site } from "../site";

// Google's brand rules require the official badge artwork for the Play logo.
// Until that file is added to public/img, this button uses text only.
export function PlayButton() {
  return (
    <a className="play" href={site.playUrl} rel="noopener noreferrer">
      <small>Get it on</small>
      <b>Google Play</b>
    </a>
  );
}
