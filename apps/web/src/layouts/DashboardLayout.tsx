import { useState } from "react";
import {
  Icon,
  Sidebar,
  SidebarBody,
  SidebarContent,
  SidebarFooter,
  SidebarHeader,
  SidebarItem,
  SidebarTrigger,
  Text,
} from "@artemdev04/design-system";
import { FolderGit2, PanelLeft } from "lucide-react";
import { useTranslation } from "react-i18next";
import { Link, Outlet, useLocation } from "react-router-dom";
import { ThemeButton } from "@/components/ThemeButton";
import { UserMenu } from "@/components/UserMenu";
import { APP_NAME } from "@/utils/config";
import { AppVersion } from "@/components/AppVersion";

const NAVIGATION = [
  { path: "/dashboard", label: "repositories.title", icon: FolderGit2 },
] as const;

/** Header and sidebar around all pages for logged-in users. */
export function DashboardLayout() {
  const { t } = useTranslation();
  const { pathname } = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <div className="flex h-screen overflow-hidden">
      <Sidebar mobileOpen={mobileOpen} onMobileOpenChange={setMobileOpen}>
        <SidebarContent dialogProps={{ className: "p-0", closeButton: true }}>
          <SidebarHeader className="h-14 flex-row items-center gap-2 px-3">
            <img src="/favicon.svg" alt="" className="size-8 shrink-0" />
            <Text
              weight="bold"
              size="lg"
              className="truncate group-data-[collapsed=true]/sidebar:hidden"
            >
              {APP_NAME}
            </Text>
          </SidebarHeader>
          <SidebarBody role="navigation" aria-label={t("layout.navigation")}>
            {NAVIGATION.map(({ path, label, icon }) => (
              <SidebarItem
                key={path}
                asChild
                title={t(label)}
                icon={<Icon as={icon} size="sm" color="inherit" />}
                isActive={pathname === path}
              >
                <Link
                  to={path}
                  aria-current={pathname === path ? "page" : undefined}
                  aria-label={t(label)}
                  onClick={() => setMobileOpen(false)}
                >
                  {t(label)}
                </Link>
              </SidebarItem>
            ))}
          </SidebarBody>
          {/* On mobile the sidebar is a drawer with its own close button */}
          <SidebarFooter className="max-md:hidden flex-row items-center justify-between">
            <div className="group-data-[collapsed=true]/sidebar:hidden">
              <AppVersion />
            </div>
            <SidebarTrigger
              aria-label={t("layout.toggleSidebar")}
              className="border-transparent"
            >
              <PanelLeft className="size-5" />
            </SidebarTrigger>
          </SidebarFooter>
        </SidebarContent>

        <div className="flex min-w-0 flex-1 flex-col">
          <header className="flex items-center h-14 shrink-0 gap-2 border-b border-border bg-surface px-4">
            <SidebarTrigger
              aria-label={t("layout.toggleSidebar")}
              className="md:hidden"
            >
              <PanelLeft className="size-4" />
            </SidebarTrigger>
            <div className="ml-auto flex items-center gap-2">
              <ThemeButton />
              <UserMenu />
            </div>
          </header>
          <main className="flex-1 overflow-auto p-6 pb-12">
            <div className="mx-auto max-w-7xl">
              <Outlet />
            </div>
          </main>
        </div>
      </Sidebar>
    </div>
  );
}
