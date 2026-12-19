import { createTheme, type MantineColorsTuple } from '@mantine/core';

const brand: MantineColorsTuple = [
  '#e8f4fc',
  '#d2e8f8',
  '#a9d2f1',
  '#7ab9e8',
  '#52a4e1',
  '#3596dc',
  '#0a6ed1',
  '#085eab',
  '#064e8c',
  '#043e6e',
];

export const theme = createTheme({
  primaryColor: 'brand',
  primaryShade: 6,
  defaultRadius: 'md',
  fontFamily: '"Segoe UI", system-ui, sans-serif',
  headings: {
    fontFamily: '"Segoe UI", system-ui, sans-serif',
    fontWeight: '600',
  },
  colors: { brand },
});
