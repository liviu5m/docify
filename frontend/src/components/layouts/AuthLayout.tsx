import React from 'react'
import type { ReactNode } from "react";

type LayoutProps = {
  children: ReactNode;
};

const AuthLayout: React.FC<LayoutProps> = ({ children }) => {
  return (
    <div className='bg-[#F3F5F7]'>
      {children}
    </div>
  )
}

export default AuthLayout
