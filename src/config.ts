export const vfxModes = ['railgun','torpedo','pixiedust','sonicboom','ripple','wireframe'] as const;
export type VfxMode = typeof vfxModes[number];
export interface Config {
  animationLength: number;
  shortAnimationLength: number;
  trailSize: number;
  animateTyping: boolean;
  respectReducedMotion: boolean;
  vfx: VfxMode[];
  steadyCursor: boolean;
  vfxOpacity: number;
  highlightLifetime: number;
  particleDensity: number;
  particleSpeed: number;
  particlePhase: number;
  particleCurl: number;
  particleLifetime: number;
  particleCount: number;
}
export const defaults: Config = {
  animationLength: 0.15, shortAnimationLength: 0.04, trailSize: 1,
  animateTyping: true, respectReducedMotion: true, vfx: [], steadyCursor: true,
  vfxOpacity: 200, highlightLifetime: .2, particleDensity: .7, particleSpeed: 10, particlePhase: 1.5, particleCurl: 1,
  particleLifetime: 0.5, particleCount: 256,
};
export function normalizeConfig(input: unknown): Config {
  const v = input && typeof input === 'object' ? input as Record<string, unknown> : {};
  const number = (key: keyof Config, min: number, max: number): number => {
    const n = v[key];
    return typeof n === 'number' && Number.isFinite(n)
      ? Math.max(min, Math.min(max, n)) : defaults[key] as number;
  };
  return {
    animationLength: number('animationLength', 0, 1),
    shortAnimationLength: number('shortAnimationLength', 0, 1),
    trailSize: number('trailSize', 0, 1),
    animateTyping: typeof v.animateTyping === 'boolean' ? v.animateTyping : defaults.animateTyping,
    respectReducedMotion: typeof v.respectReducedMotion === 'boolean' ? v.respectReducedMotion : true,
    vfx: [...new Set((Array.isArray(v.vfx)?v.vfx:[v.vfx]).filter((mode): mode is VfxMode => vfxModes.includes(mode as VfxMode)))],
    steadyCursor: typeof v.steadyCursor === 'boolean' ? v.steadyCursor : true,
    vfxOpacity: number('vfxOpacity', 0, 255),
    highlightLifetime: number('highlightLifetime', 0, 2),
    particleDensity: number('particleDensity', 0, 100),
    particleSpeed: number('particleSpeed', 0, 200),
    particlePhase: number('particlePhase', 0, 20),
    particleCurl: number('particleCurl', 0, 20),
    particleLifetime: number('particleLifetime', 0.05, 2),
    particleCount: Math.round(number('particleCount', 0, 256)),
  };
}
