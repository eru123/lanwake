import { site } from "../site";

// The image is Google's official "Get it on Google Play" badge. Keep its
// proportions, and do not edit or recolor it. Google's brand rules apply.
export function PlayButton() {
  return (
    <a className="play-badge" href={site.playUrl} rel="noopener noreferrer">
      <img src="/img/google-play-badge.svg" width="202" height="60" alt="Get it on Google Play" />
    </a>
  );
}
