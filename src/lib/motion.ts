import { AccessibilityInfo } from 'react-native';
import { useEffect, useState } from 'react';
import { motion } from '../theme';

/**
 * Movimento (DESIGN.md §6). Durações/curvas têm fonte única no theme.ts
 * (`motion`) e são reexportadas aqui para consumo pelos componentes.
 */

export const durations = motion.duration;
export const easing = motion.easing;

/** Stagger de listas, índice 0-based: delay = min(i * 40, 240). */
export function staggerDelay(index: number): number {
  return Math.min(index * motion.stagger.step, motion.stagger.max);
}

/**
 * Regra única de reduced-motion do app (mesmo padrão do SeasonalLayer):
 * AccessibilityInfo.isReduceMotionEnabled + listener `reduceMotionChanged`.
 * Todo animador consulta este hook; com flag ativa, animação vira estado
 * seco (render imediato, sem loop).
 */
export function useReducedMotion(): boolean {
  const [reduced, setReduced] = useState(false);
  useEffect(() => {
    AccessibilityInfo.isReduceMotionEnabled()
      .then(setReduced)
      .catch(() => undefined);
    const sub = AccessibilityInfo.addEventListener('reduceMotionChanged', setReduced);
    return () => sub.remove();
  }, []);
  return reduced;
}
