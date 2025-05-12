import { useDerivedValue, useSharedValue, scrollTo } from 'react-native-reanimated';

export function useScrollTab({ animatedRef, xTranslation }) {
  useDerivedValue(() => {
    scrollTo(animatedRef, xTranslation.value, 0, true);
  });
}
