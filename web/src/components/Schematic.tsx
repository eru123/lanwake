// Fig. 1 on the home page: the phone broadcasts through the router, and only
// the computer with the matching MAC address wakes. The device names and MAC
// addresses are examples.

type Kind = "desk" | "srv" | "nas";
interface Machine { name: string; mac: string; awake: boolean; kind: Kind }

const machines: Machine[] = [
  { name: "Dell 9020", mac: "F8:B1:56:BC:C1:63", awake: true, kind: "desk" },
  { name: "Home Server", mac: "3C:7C:3F:1A:22:9E", awake: false, kind: "srv" },
  { name: "NAS", mac: "00:11:32:8A:4F:10", awake: false, kind: "nas" },
];

function Icon({ x, y, m, s }: { x: number; y: number; m: Machine; s: number }) {
  const cls = m.awake ? "dv awake" : "dv";
  if (m.kind === "desk") {
    return (
      <g className={cls}>
        <rect x={x} y={y} width={92 * s} height={60 * s} rx={4} />
        <path d={`M${x + 36 * s} ${y + 60 * s}v${12 * s}M${x + 26 * s} ${y + 74 * s}h${40 * s}`} />
        <rect x={x + 104 * s} y={y - 6 * s} width={30 * s} height={80 * s} rx={3} />
        {m.awake && <path className="screen" d={`M${x + 10 * s} ${y + 14 * s}h${46 * s}M${x + 10 * s} ${y + 26 * s}h${66 * s}M${x + 10 * s} ${y + 38 * s}h${34 * s}`} />}
      </g>
    );
  }
  if (m.kind === "srv") {
    return (
      <g className={cls}>
        {[0, 1, 2].map((i) => (
          <g key={i}>
            <rect x={x} y={y + i * 22 * s} width={134 * s} height={18 * s} rx={3} />
            <path d={`M${x + 10 * s} ${y + (9 + i * 22) * s}h${20 * s}`} />
          </g>
        ))}
      </g>
    );
  }
  return (
    <g className={cls}>
      <rect x={x} y={y} width={134 * s} height={64 * s} rx={4} />
      {[0, 1, 2, 3].map((i) => (
        <rect key={i} x={x + (12 + i * 30) * s} y={y + 12 * s} width={22 * s} height={40 * s} rx={2} />
      ))}
    </g>
  );
}

function Label({ x, y, m, small }: { x: number; y: number; m: Machine; small?: boolean }) {
  return (
    <g>
      <text x={x} y={y} className="t-name">{m.name}</text>
      <text x={x} y={y + (small ? 18 : 20)} className="t-mono">{m.mac}</text>
      <text x={x} y={y + (small ? 36 : 40)} className={m.awake ? "t-state on" : "t-state"}>
        {m.awake ? "AWAKE" : "ASLEEP"}
      </text>
    </g>
  );
}

function Phone({ x, y, w, h }: { x: number; y: number; w: number; h: number }) {
  const cx = x + w / 2;
  const cy = y + h * 0.46;
  return (
    <g>
      <rect className="dv" x={x} y={y} width={w} height={h} rx={12} />
      <circle cx={cx} cy={cy} r={w * 0.26} className="btn" />
      <path className="btn-icon" d={`M${cx} ${cy - 10}v9M${cx - 6.5} ${cy - 5.5}a9 9 0 1 0 13 0`} />
    </g>
  );
}

function Router({ x, y, w }: { x: number; y: number; w: number }) {
  return (
    <g>
      <rect className="dv" x={x} y={y} width={w} height={44} rx={6} />
      {[0, 1, 2, 3].map((i) => <circle key={i} cx={x + 26 + i * 16} cy={y + 22} r={3.2} className="led" />)}
    </g>
  );
}

export function SchematicWide() {
  return (
    <svg className="schem wide" viewBox="0 0 1120 440" role="img" aria-labelledby="fig1-title">
      <title id="fig1-title">A phone sends a magic packet through the router. Only the Dell 9020 with the matching MAC address wakes. The Home Server and the NAS stay asleep.</title>
      <Phone x={40} y={150} w={76} h={140} />
      <text x={40} y={320} className="t-name">Your phone</text>
      <text x={40} y={340} className="t-mono">LAN Wake · Wi-Fi</text>
      <path className="air" d="M140 220H330" />
      <text x={160} y={206} className="t-mono g">A · BROADCAST × 3</text>
      <Router x={340} y={198} w={150} />
      <path className="wire" d="M370 198v-30M460 198v-30" />
      <text x={340} y={272} className="t-name">Router</text>
      <text x={340} y={292} className="t-mono">192.168.1.0/24</text>
      <path className="wire" d="M490 220H600M600 70V370M600 70H680M600 220H680M600 370H680" />
      <path className="hot" d="M490 220H600V70H680" pathLength={100} />
      <rect className="tag" x={606} y={120} width={128} height={24} rx={4} />
      <text x={616} y={136} className="t-tag">102 B · UDP 9</text>
      <text x={700} y={22} className="t-mono g">B · MAC MATCHED · C · POWER ON</text>
      {machines.map((m, i) => (
        <g key={m.name}>
          <Icon x={700} y={40 + i * 150} m={m} s={1} />
          <Label x={860} y={62 + i * 150} m={m} />
        </g>
      ))}
    </svg>
  );
}

export function SchematicTall() {
  return (
    <svg className="schem tall" viewBox="0 0 350 640" role="img" aria-labelledby="fig1t-title">
      <title id="fig1t-title">A phone sends a magic packet through the router. Only the Dell 9020 with the matching MAC address wakes.</title>
      <Phone x={1} y={10} w={56} h={100} />
      <text x={76} y={52} className="t-name">Your phone</text>
      <text x={76} y={71} className="t-mono">LAN Wake · Wi-Fi</text>
      <path className="air" d="M28 116V176" />
      <text x={40} y={152} className="t-mono g">A · BROADCAST × 3</text>
      <Router x={1} y={182} w={120} />
      <text x={140} y={200} className="t-name">Router</text>
      <text x={140} y={219} className="t-mono">192.168.1.0/24</text>
      <path className="wire" d="M28 226V540M28 300H70M28 420H70M28 540H70" />
      <path className="hot" d="M28 226V300H70" pathLength={100} />
      <rect className="tag" x={38} y={240} width={112} height={22} rx={4} />
      <text x={46} y={255} className="t-tag">102 B · UDP 9</text>
      {machines.map((m, i) => {
        const y = 300 + i * 120;
        const icon = m.kind === "desk" ? { x: 78, y: y - 26 } : m.kind === "srv" ? { x: 78, y: y - 26 } : { x: 78, y: y - 24 };
        return (
          <g key={m.name}>
            <Icon x={icon.x} y={icon.y} m={m} s={0.7} />
            <Label x={190} y={y - 10} m={m} small />
          </g>
        );
      })}
    </svg>
  );
}
