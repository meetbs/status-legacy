import { useDerivedValue, useSharedValue, scrollTo } from 'react-native-reanimated';

export function useScrollTab({ animatedRef, initialTabId, tabWidth }) {
  const tabValue = useSharedValue(initialTabId);
  useDerivedValue(() => {
    scrollTo(animatedRef, tabValue.value * tabWidth, 0, true);
  });

  return tabValue;
}
