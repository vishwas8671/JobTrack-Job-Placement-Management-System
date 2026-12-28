import React, { useCallback, useEffect, useState } from 'react';
import { Search, Users } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { adminApi } from '../../api/adminApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { formatDate } from '../../utils/formatters';

export default function AdminUsersPage() {
  const { user: currentAdmin } = useAuth();
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);

  const load = useCallback(async (overridePage = page) => {
    setLoading(true);
    try {
      const params = {
        page: overridePage,
        size: 10,
        ...(search.trim() && { search: search.trim() }),
        ...(roleFilter && { role: roleFilter }),
        ...(statusFilter && { status: statusFilter }),
      };
      setData(await adminApi.getUsers(params));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load users.'));
    } finally {
      setLoading(false);
    }
  }, [search, roleFilter, statusFilter, page]);

  useEffect(() => {
    load();
  }, [roleFilter, statusFilter, page]);

  const changeStatus = async (userId, nextStatus) => {
    try {
      await adminApi.updateUserStatus(userId, nextStatus);
      toast.success('Account status updated.');
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to update user status.'));
    }
  };

  return (
    <DashboardLayout
      title="Users & Approvals"
      subtitle="Approve pending recruiters, manage student accounts, and control access."
    >
      <Card>
        <form
          onSubmit={(e) => { e.preventDefault(); setPage(0); load(0); }}
          className="flex flex-col sm:flex-row gap-3 mb-5"
        >
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search name or email..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600"
            />
          </div>
          <select
            value={roleFilter}
            onChange={(e) => { setRoleFilter(e.target.value); setPage(0); }}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
          >
            <option value="">All Roles</option>
            <option value="STUDENT">Students</option>
            <option value="RECRUITER">Recruiters</option>
            <option value="ADMIN">Admins</option>
          </select>
          <select
            value={statusFilter}
            onChange={(e) => { setStatusFilter(e.target.value); setPage(0); }}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
          >
            <option value="">All Statuses</option>
            <option value="ACTIVE">Active</option>
            <option value="PENDING_APPROVAL">Pending Approval</option>
            <option value="DEACTIVATED">Deactivated</option>
            <option value="REJECTED">Rejected</option>
          </select>
          <Button type="submit">Filter</Button>
        </form>

        {loading ? (
          <LoadingSpinner label="Loading user directory..." />
        ) : data.content?.length === 0 ? (
          <EmptyState icon={Users} title="No users found" description="Try adjusting your filters." />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">User</th>
                    <th className="pb-3 pr-4">Role</th>
                    <th className="pb-3 pr-4">College / Company</th>
                    <th className="pb-3 pr-4">Joined</th>
                    <th className="pb-3 pr-4">Status</th>
                    <th className="pb-3 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((u) => (
                    <tr key={u.id} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4">
                        <p className="font-semibold text-navy-900">{u.fullName}</p>
                        <p className="text-xs text-slate-500">{u.email}</p>
                      </td>
                      <td className="py-3.5 pr-4">
                        <Badge status="APPLIED" label={u.role} />
                      </td>
                      <td className="py-3.5 pr-4 text-slate-600">{u.organizationOrCollege || '—'}</td>
                      <td className="py-3.5 pr-4 text-slate-500 text-xs">{formatDate(u.createdAt)}</td>
                      <td className="py-3.5 pr-4"><Badge status={u.status} /></td>
                      <td className="py-3.5 text-right">
                        {u.id === currentAdmin?.id ? (
                          <span className="text-xs text-slate-400">Current user</span>
                        ) : (
                          <div className="inline-flex items-center gap-1.5">
                            {u.status === 'PENDING_APPROVAL' && (
                              <>
                                <Button size="sm" variant="success" onClick={() => changeStatus(u.id, 'ACTIVE')}>
                                  Approve
                                </Button>
                                <Button size="sm" variant="danger" onClick={() => changeStatus(u.id, 'REJECTED')}>
                                  Reject
                                </Button>
                              </>
                            )}
                            {u.status === 'ACTIVE' && (
                              <Button size="sm" variant="secondary" onClick={() => changeStatus(u.id, 'DEACTIVATED')}>
                                Deactivate
                              </Button>
                            )}
                            {(u.status === 'DEACTIVATED' || u.status === 'REJECTED') && (
                              <Button size="sm" variant="success" onClick={() => changeStatus(u.id, 'ACTIVE')}>
                                Activate
                              </Button>
                            )}
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onPageChange={setPage}
            />
          </>
        )}
      </Card>
    </DashboardLayout>
  );
}
