import { FC, ReactNode, useState } from "react";
import { AuthState, RootContext } from "./RootContext";

type Props = {
    children: ReactNode
}

const RootProvider: FC<Props> = ({children}) => {
    const [AUTH, SET_AUTH] = useState<AuthState>({status: "loading"})
    const values = {
        AUTH,
        SET_AUTH
    }

    return (
        <RootContext.Provider value={values}>
            {children}
        </RootContext.Provider>
    )
}

export default RootProvider