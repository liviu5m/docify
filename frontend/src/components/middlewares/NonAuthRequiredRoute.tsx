import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";

interface NonAuthRequiredRouteProps {
  children: ReactNode;
}

const NonAuthRequiredRoute: React.FC<NonAuthRequiredRouteProps> = ({
  children,
}) => {

  

  return <>{children}</>;
};

export default NonAuthRequiredRoute;