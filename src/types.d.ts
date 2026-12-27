declare namespace NodeJS {
  interface Require {
    context(
      path: string,
      deep?: boolean,
      filter?: RegExp,
    ): { keys(): string[]; (key: string): unknown };
  }
}
