import type { Role } from "@/types";

/** Déclarations TypeScript du module demoAccounts.js. */
export interface DemoAccount { role: Role; label: string; login: string; mdp: string }

export declare const DEMO_MODE: boolean;
export declare const DEMO_ACCOUNTS: DemoAccount[];
export declare const ROLES_PLATEFORME: { role: Role; label: string }[];
