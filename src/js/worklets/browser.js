import { useDerivedValue, useSharedValue, scrollTo } from 'react-native-reanimated';

export function useScrollTab({ animatedRef, initialTabIdx, tabWidth }) {
  const tabValue = useSharedValue(initialTabIdx);
  useDerivedValue(() => {
    scrollTo(animatedRef, tabValue.value * tabWidth, 0, true);
  });

  return tabValue;
}
