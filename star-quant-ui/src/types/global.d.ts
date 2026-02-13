declare global {
  /**
   * 响应数据
   */
  interface R<T = any> {
    code: number;
    msg: string;
    data: T;
  }

  /**
   * 分页数据
   */
  interface RPage<T = any> {
    content: T[];
    total: number;
    pages: number;
  }

  /**
   * 下拉选项数据类型
   */
  interface OptionType {
    value: string | number;
    label: string;
    children?: OptionType[];
  }
}

export {}
