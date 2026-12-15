import { createContext, Dispatch, SetStateAction, useContext } from "react";
import { User } from "../api";

export type AuthState = { status: 'loading' } | { status: 'guest' } | { status: 'authenticated'; user: User };

type Props = {
    AUTH: AuthState
    SET_AUTH: Dispatch<SetStateAction<AuthState>>
}

export const RootContext = createContext({} as Props)
export const useRootContext = () => useContext(RootContext)