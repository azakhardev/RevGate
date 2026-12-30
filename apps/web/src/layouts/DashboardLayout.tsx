import { useState } from "react";
import {
  Icon,
  Sidebar,
  SidebarBody,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarHeader,
  SidebarItem,
  SidebarTrigger,
  Text,
} from "@artemdev04/design-system";
import { FolderGit2, PanelLeft, Users, type LucideIcon } from "lucide-react";
import { useTranslation } from "react-i18next";
import { Link, Outlet, useLocation } from "react-router-dom";
import { ThemeButton } from "@/components/ThemeButton";
import { UserMenu } from "@/components/UserMenu";
import { useSession } from "@/hooks/useSession";
import { APP_NAME } from "@/utils/config";
import { AppVersion } from "@/components/AppVersion";

/** Header and sidebar around all pages for logged-in users. */
export function DashboardLayout() {
  const { t } = useTranslation();
  const { data: user } = useSession();
  const [mobileOpen, setMobileOpen] = useState(false);
  const closeMobile = () => setMobileOpen(false);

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
            <NavigationItem
              path="/dashboard"
              label={t("repositories.title")}
              icon={FolderGit2}
              onNavigate={closeMobile}
            />
            {user?.role === "SUPER_ADMIN" && (
              <SidebarGroup title={t("layout.administration")} defaultOpen>
                <NavigationItem
                  path="/admin/users"
                  label={t("users.title")}
                  icon={Users}
                  onNavigate={closeMobile}
                />
              </SidebarGroup>
            )}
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

function NavigationItem({
  path,
  label,
  icon,
  onNavigate,
}: {
  path: string;
  label: string;
  icon: LucideIcon;
  onNavigate: () => void;
}) {
  const isActive = useLocation().pathname === path;

  return (
    <SidebarItem
      asChild
      title={label}
      icon={<Icon as={icon} size="sm" color="inherit" />}
      isActive={isActive}
    >
      <Link
        to={path}
        aria-current={isActive ? "page" : undefined}
        aria-label={label}
        onClick={onNavigate}
      >
        {label}
      </Link>
    </SidebarItem>
  );
}
