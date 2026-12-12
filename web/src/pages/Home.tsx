import { GitHubButton } from "../components/GitHubButton";
import { PlayButton } from "../components/PlayButton";
import { SchematicTall, SchematicWide } from "../components/Schematic";
import { site } from "../site";

const callouts = [
  { k: "01 · Network", h: "Knows where you are", p: "The header shows your network and IP address, so you know the packet can reach.", cls: "c1" },
  { k: "02 · Power", h: "The big button", p: "Tap it once. The app sends the packet 3 times to make sure it arrives.", cls: "c2" },
  { k: "03 · Devices", h: "All your computers", p: "Save each one by name and MAC address. Edit or delete it at any time.", cls: "c3" },
  { k: "04 · Quick wake", h: "A button on every row", p: "Wake any saved computer without selecting it first.", cls: "c4" },
];

const inside: [string, string][] = [
  ["One-tap wake", "3 packets"],
  ["Saved devices", "Name and MAC"],
  ["Keep awake", "Every 60 s"],
  ["Light and dark mode", "Follows system"],
  ["App size", site.appSize],
];

const outside = ["Ads", "Trackers and analytics", "Accounts", "Servers", "Internet connections"];

const steps = [
  { h: "BIOS or UEFI", p: <>Turn on Wake-on-LAN. Look under Power Management.</> },
  { h: "Network adapter", p: <>Allow the adapter to wake the computer. On Windows, turn off Fast Startup.</> },
  { h: "Ethernet cable", p: <>Connect the computer by cable. Most Wi-Fi cards cannot wake a computer.</> },
  { h: "Add it", p: <>Run <code>ipconfig /all</code> or <code>ip link</code>, copy the MAC address and add it in the app.</> },
];

export function Home() {
  return (
    <>
      <div className="wrap">
        <div className="titleblock">
          <h1>Wake your computer <i>from the couch.</i></h1>
          <dl className="tb">
            <div><dt>Drawing</dt><dd>LAN-WAKE-01</dd></div>
            <div><dt>Subject</dt><dd>Wake-on-LAN</dd></div>
            <div><dt>Platform</dt><dd>{site.minAndroid}+</dd></div>
            <div><dt>Price</dt><dd>Free</dd></div>
          </dl>
        </div>
        <figure className="fig">
          <SchematicWide />
          <SchematicTall />
          <figcaption className="figcap lab">
            <span>Fig. 1. One tap sends a magic packet. Only the matching computer wakes.</span>
            <span className="nts">Not to scale</span>
          </figcaption>
        </figure>
        <div className="intro">
          <p>LAN Wake sends a Wake-on-LAN packet across your home or office network. The computer with the matching address turns on. The others keep sleeping.</p>
          <div className="act">
            <PlayButton />
            <GitHubButton />
          </div>
        </div>
      </div>

      <section id="how" className="sec">
        <div className="wrap">
          <div className="sh"><span className="no">02 / The app</span><h2>Everything is <i>one tap</i> away.</h2></div>
          <div className="anno">
            <div className="side l">
              <span className="ln n1" aria-hidden="true" />
              <span className="ln n3" aria-hidden="true" />
              {[callouts[0], callouts[2]].map((c) => (
                <div key={c.k} className={`call ${c.cls}`}>
                  <div className="k">{c.k}</div>
                  <h3>{c.h}</h3>
                  <p>{c.p}</p>
                </div>
              ))}
            </div>
            <img src="/img/app-home.webp" width="420" height="790" alt="The LAN Wake home screen with a power button and a list of saved computers." />
            <div className="side r">
              <span className="ln n2" aria-hidden="true" />
              <span className="ln n4" aria-hidden="true" />
              {[callouts[1], callouts[3]].map((c) => (
                <div key={c.k} className={`call ${c.cls}`}>
                  <div className="k">{c.k}</div>
                  <h3>{c.h}</h3>
                  <p>{c.p}</p>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      <section id="inside" className="sec">
        <div className="wrap">
          <div className="sh"><span className="no">03 / Inside</span><h2>What is in the box. <i>What is not.</i></h2></div>
          <div className="inout">
            <div>
              <h3>Inside</h3>
              <ul>{inside.map(([a, b]) => <li key={a}>{a}<span>{b}</span></li>)}</ul>
            </div>
            <div className="out">
              <h3>Not inside</h3>
              <ul>{outside.map((a) => <li key={a}><s>{a}</s><span>0</span></li>)}</ul>
            </div>
          </div>
        </div>
      </section>

      <section id="setup" className="sec">
        <div className="wrap">
          <div className="sh"><span className="no">04 / Setup</span><h2>Four steps, <i>done once.</i></h2></div>
          <ol className="setup">
            {steps.map((s, i) => (
              <li key={s.h}><span className="n">{i + 1}</span><h3>{s.h}</h3><p>{s.p}</p></li>
            ))}
          </ol>
          <div className="ready">
            <span>Ready? The packet is waiting.</span>
            <PlayButton />
          </div>
          <p className="help">Computer still asleep? Read the <a href="/support">troubleshooting guide</a>.</p>
        </div>
      </section>
    </>
  );
}
