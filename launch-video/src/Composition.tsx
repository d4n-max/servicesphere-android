import React from "react";
import {
  AbsoluteFill,
  Composition,
  Easing,
  Img,
  interpolate,
  staticFile,
  useCurrentFrame,
  useVideoConfig,
} from "remotion";

const PURPLE = "#7C3AED";
const INK = "#111827";
const TOTAL_FRAMES = 930;

type ShotName =
  | "dashboard.png"
  | "calendar.png"
  | "quote-detail.png"
  | "invoice-export.png"
  | "share-quote.png";

const easeOut = Easing.bezier(0.16, 1, 0.3, 1);

const enter = (frame: number, start: number, length = 16) =>
  interpolate(frame, [start, start + length], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: easeOut,
  });

const exit = (frame: number, end: number, length = 12) =>
  interpolate(frame, [end - length, end], [1, 0], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.7, 0, 0.84, 0),
  });

const sceneOpacity = (frame: number, from: number, until: number) =>
  Math.min(enter(frame, from), exit(frame, until));

const Wordmark: React.FC<{light?: boolean}> = ({light = false}) => (
  <div style={{display: "flex", alignItems: "center", gap: 18}}>
    <Img
      src={staticFile("servicesphere-icon.png")}
      style={{width: 56, height: 56, borderRadius: 16}}
    />
    <span style={{fontSize: 36, fontWeight: 800, letterSpacing: -1.5, color: light ? "white" : PURPLE}}>
      ServiceSphere
    </span>
  </div>
);

const Phone: React.FC<{
  src: ShotName;
  frame: number;
  from: number;
  until: number;
  crop?: string;
  side?: "left" | "right" | "center";
}> = ({src, frame, from, until, crop = "0px", side = "center"}) => {
  const opacity = sceneOpacity(frame, from, until);
  const progress = enter(frame, from + 3, 20);
  const x = side === "left" ? -90 : side === "right" ? 90 : 0;
  const y = interpolate(progress, [0, 1], [100, 0]);
  const scale = interpolate(progress, [0, 1], [0.88, 1]);

  return (
    <div
      style={{
        width: 560,
        height: 1170,
        overflow: "hidden",
        borderRadius: 72,
        border: "14px solid #101827",
        background: "#fff",
        boxShadow: "0 42px 80px rgba(35, 15, 84, 0.32)",
        opacity,
        translate: `${x}px ${y}px`,
        scale,
      }}
    >
      <div style={{height: 38, background: "#101827", position: "relative", zIndex: 1}}>
        <div style={{width: 170, height: 25, background: "#101827", borderRadius: "0 0 22px 22px", margin: "0 auto"}} />
      </div>
      <Img
        src={staticFile(src)}
        style={{width: "100%", height: "auto", translate: `0 ${crop}`}}
      />
    </div>
  );
};

const Kicker: React.FC<{children: React.ReactNode; light?: boolean}> = ({children, light = false}) => (
  <div
    style={{
      color: light ? "#DDD6FE" : PURPLE,
      fontSize: 30,
      fontWeight: 800,
      letterSpacing: 3.5,
      textTransform: "uppercase",
      marginBottom: 24,
    }}
  >
    {children}
  </div>
);

const Headline: React.FC<{children: React.ReactNode; light?: boolean; small?: boolean}> = ({children, light = false, small = false}) => (
  <div
    style={{
      color: light ? "white" : INK,
      fontSize: small ? 70 : 94,
      lineHeight: 1.02,
      fontWeight: 850,
      letterSpacing: -4.5,
      maxWidth: 910,
    }}
  >
    {children}
  </div>
);

const Supporting: React.FC<{children: React.ReactNode; light?: boolean}> = ({children, light = false}) => (
  <div style={{color: light ? "#EDE9FE" : "#5F6675", fontSize: 42, lineHeight: 1.25, fontWeight: 500, marginTop: 28, maxWidth: 850}}>
    {children}
  </div>
);

const Scene: React.FC<{
  frame: number;
  from: number;
  until: number;
  children: React.ReactNode;
}> = ({frame, from, until, children}) => (
  <div style={{opacity: sceneOpacity(frame, from, until), position: "absolute", inset: 0}}>{children}</div>
);

const FeatureCard: React.FC<{icon: string; title: string; body: string; frame: number; start: number}> = ({icon, title, body, frame, start}) => {
  const progress = enter(frame, start, 14);
  return (
    <div
      style={{
        display: "flex",
        alignItems: "center",
        gap: 25,
        padding: "28px 32px",
        background: "rgba(255,255,255,0.96)",
        borderRadius: 30,
        boxShadow: "0 16px 45px rgba(33, 18, 74, 0.13)",
        opacity: progress,
        translate: `0 ${interpolate(progress, [0, 1], [42, 0])}px`,
      }}
    >
      <div style={{width: 76, height: 76, borderRadius: 24, display: "flex", alignItems: "center", justifyContent: "center", background: "#F0EAFF", color: PURPLE, fontSize: 42, fontWeight: 700}}>{icon}</div>
      <div>
        <div style={{color: INK, fontSize: 38, fontWeight: 800, letterSpacing: -1.2}}>{title}</div>
        <div style={{color: "#667085", fontSize: 29, fontWeight: 500, marginTop: 5}}>{body}</div>
      </div>
    </div>
  );
};

export const ServiceSphereLaunch: React.FC = () => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();
  const pulse = 1 + Math.sin((frame / fps) * Math.PI * 2) * 0.025;

  return (
    <AbsoluteFill style={{fontFamily: "Arial, Helvetica, sans-serif", background: "#F8F7FC", overflow: "hidden"}}>
      <AbsoluteFill style={{background: "radial-gradient(circle at 20% 10%, #E9DFFF 0, transparent 32%), radial-gradient(circle at 85% 75%, #DDEBFF 0, transparent 31%)"}} />

      <Scene frame={frame} from={0} until={92}>
        <AbsoluteFill style={{background: "linear-gradient(145deg, #1B0A47 0%, #481A9C 52%, #7C3AED 100%)"}} />
        <div style={{position: "absolute", width: 680, height: 680, borderRadius: 680, background: "rgba(255,255,255,0.09)", top: -180, right: -200}} />
        <div style={{position: "absolute", inset: "120px 88px", display: "flex", flexDirection: "column", justifyContent: "space-between"}}>
          <Wordmark light />
          <div>
            <Kicker light>Built for field work</Kicker>
            <Headline light>Run the job.<br />Not the admin.</Headline>
            <Supporting light>Meet the all-in-one workspace for service businesses.</Supporting>
          </div>
          <div style={{display: "flex", justifyContent: "center", paddingBottom: 120}}>
            <div style={{width: 280, height: 280, padding: 22, background: "rgba(255,255,255,0.15)", borderRadius: 80, boxShadow: "0 30px 90px rgba(0,0,0,0.28)", scale: pulse}}>
              <Img src={staticFile("servicesphere-icon.png")} style={{width: "100%", height: "100%", borderRadius: 58}} />
            </div>
          </div>
        </div>
      </Scene>

      <Scene frame={frame} from={82} until={208}>
        <div style={{position: "absolute", inset: "110px 82px", display: "flex", flexDirection: "column"}}>
          <Wordmark />
          <div style={{marginTop: 84}}>
            <Kicker>One workspace</Kicker>
            <Headline>Everything your business needs.</Headline>
          </div>
          <div style={{position: "absolute", right: -70, bottom: -420}}>
            <Phone src="dashboard.png" frame={frame} from={92} until={208} side="right" />
          </div>
          <div style={{marginTop: 78, display: "flex", flexDirection: "column", gap: 22, width: 530, zIndex: 1}}>
            <FeatureCard icon="⌘" title="Jobs" body="Track work in motion" frame={frame} start={120} />
            <FeatureCard icon="◉" title="Clients" body="Keep every detail close" frame={frame} start={142} />
            <FeatureCard icon="↗" title="Revenue" body="See the whole picture" frame={frame} start={164} />
          </div>
        </div>
      </Scene>

      <Scene frame={frame} from={198} until={318}>
        <div style={{position: "absolute", inset: "110px 82px", display: "flex", flexDirection: "column"}}>
          <Kicker>Schedule with confidence</Kicker>
          <Headline>Never lose track of a job.</Headline>
          <Supporting>Plan visits, follow job status, and keep timely reminders in one place.</Supporting>
          <div style={{display: "flex", justifyContent: "center", marginTop: 70}}>
            <Phone src="calendar.png" frame={frame} from={212} until={318} crop="-50px" />
          </div>
        </div>
        <div style={{position: "absolute", left: 96, bottom: 270, background: "#F0EAFF", color: "#5522B5", fontSize: 31, fontWeight: 800, padding: "22px 28px", borderRadius: 25, opacity: enter(frame, 238, 12)}}>Calendar + reminders</div>
      </Scene>

      <Scene frame={frame} from={308} until={438}>
        <div style={{position: "absolute", inset: "110px 82px", display: "flex", flexDirection: "column"}}>
          <Kicker>Win the work</Kicker>
          <Headline>Build professional quotes in minutes.</Headline>
          <Supporting>Line items, tax, discounts, totals — ready to share on the spot.</Supporting>
          <div style={{position: "absolute", right: -80, bottom: -310}}>
            <Phone src="quote-detail.png" frame={frame} from={324} until={438} side="right" crop="-180px" />
          </div>
          <div style={{marginTop: 64, display: "flex", flexDirection: "column", gap: 18, width: 470}}>
            {["Line items", "Tax & discounts", "Client-ready total"].map((item, index) => (
              <div key={item} style={{display: "flex", alignItems: "center", gap: 18, color: INK, fontSize: 34, fontWeight: 700, opacity: enter(frame, 345 + index * 15, 12)}}>
                <div style={{width: 34, height: 34, borderRadius: 20, background: PURPLE, color: "white", display: "flex", alignItems: "center", justifyContent: "center", fontSize: 22}}>✓</div>{item}
              </div>
            ))}
          </div>
        </div>
      </Scene>

      <Scene frame={frame} from={428} until={548}>
        <AbsoluteFill style={{background: "linear-gradient(145deg, #F6F1FF 0%, #FFFFFF 58%, #EAF3FF 100%)"}} />
        <div style={{position: "absolute", inset: "110px 82px", display: "flex", flexDirection: "column"}}>
          <Kicker>Ready to bill</Kicker>
          <Headline>Turn completed work into an invoice.</Headline>
          <Supporting>Keep your billing clear, consistent, and right in your pocket.</Supporting>
          <div style={{display: "flex", justifyContent: "center", marginTop: 58}}>
            <Phone src="invoice-export.png" frame={frame} from={444} until={548} crop="-170px" />
          </div>
        </div>
      </Scene>

      <Scene frame={frame} from={538} until={658}>
        <AbsoluteFill style={{background: "linear-gradient(145deg, #241052 0%, #4C1D95 60%, #6D28D9 100%)"}} />
        <div style={{position: "absolute", inset: "120px 82px", display: "flex", flexDirection: "column"}}>
          <Kicker light>Proof built in</Kicker>
          <Headline light small>Leave every job with the details covered.</Headline>
          <div style={{display: "flex", flexDirection: "column", gap: 26, marginTop: 82}}>
            <FeatureCard icon="▣" title="Photo proof" body="Document work as it happens" frame={frame} start={566} />
            <FeatureCard icon="✎" title="Client signatures" body="Capture approval on the job" frame={frame} start={588} />
            <FeatureCard icon="✓" title="Status tracking" body="Keep every job moving" frame={frame} start={610} />
          </div>
        </div>
      </Scene>

      <Scene frame={frame} from={648} until={778}>
        <div style={{position: "absolute", inset: "110px 82px", display: "flex", flexDirection: "column"}}>
          <Kicker>Send it instantly</Kicker>
          <Headline>PDFs and follow-ups, ready when you are.</Headline>
          <Supporting>Share professional quotes, invoices, and client messages without leaving the field.</Supporting>
          <div style={{position: "absolute", right: -60, bottom: -330}}>
            <Phone src="share-quote.png" frame={frame} from={666} until={778} side="right" crop="-170px" />
          </div>
          <div style={{marginTop: 70, padding: "22px 26px", width: 440, borderRadius: 26, background: "#E8FBF0", color: "#0C8E4F", fontSize: 31, fontWeight: 800, opacity: enter(frame, 700, 12)}}>Share from your phone ↗</div>
        </div>
      </Scene>

      <Scene frame={frame} from={768} until={852}>
        <AbsoluteFill style={{background: "#F3EEFF"}} />
        <div style={{position: "absolute", inset: "150px 88px", display: "flex", flexDirection: "column", justifyContent: "center", alignItems: "center", textAlign: "center"}}>
          <div style={{width: 160, height: 160, borderRadius: 50, background: "#E3D7FF", display: "flex", alignItems: "center", justifyContent: "center", color: PURPLE, fontSize: 78, opacity: enter(frame, 782, 16)}}>⌁</div>
          <div style={{marginTop: 52, opacity: enter(frame, 796, 16)}}>
            <Kicker>Made for the field</Kicker>
            <Headline small>Offline-first records. Local backup tools.</Headline>
            <Supporting>Keep your business data with you, wherever work takes you.</Supporting>
          </div>
        </div>
      </Scene>

      <Scene frame={frame} from={842} until={TOTAL_FRAMES}>
        <AbsoluteFill style={{background: "linear-gradient(145deg, #17083D 0%, #4C1D95 56%, #7C3AED 100%)"}} />
        <div style={{position: "absolute", inset: "120px 82px", display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", textAlign: "center"}}>
          <div style={{width: 194, height: 194, padding: 14, background: "rgba(255,255,255,0.16)", borderRadius: 58, opacity: enter(frame, 856, 16), scale: interpolate(enter(frame, 856, 16), [0, 1], [0.76, 1])}}>
            <Img src={staticFile("servicesphere-icon.png")} style={{width: "100%", height: "100%", borderRadius: 44}} />
          </div>
          <div style={{marginTop: 46, opacity: enter(frame, 868, 15)}}>
            <Headline light small>ServiceSphere</Headline>
            <Supporting light>Run your field-service business from your phone.</Supporting>
          </div>
          <div style={{marginTop: 54, padding: "24px 38px", borderRadius: 28, background: "white", color: "#5422B6", fontSize: 35, fontWeight: 850, opacity: enter(frame, 884, 14)}}>Download on Google Play</div>
        </div>
      </Scene>
    </AbsoluteFill>
  );
};

export const MyComposition: React.FC = () => (
  <Composition
    id="ServiceSphereLaunch"
    component={ServiceSphereLaunch}
    durationInFrames={TOTAL_FRAMES}
    fps={30}
    width={1080}
    height={1920}
    defaultProps={{}}
  />
);
