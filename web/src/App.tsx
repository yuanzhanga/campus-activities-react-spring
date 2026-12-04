import { useEffect, useMemo, useState } from 'react';
import type { FormEvent } from 'react';
import axios from 'axios';
import {
  askActivity,
  checkin,
  createActivity,
  dropActivity,
  getWorkspace,
  login,
  logout,
  markNotificationsRead,
  openCheckin,
  projectDecision,
  publishActivity,
  registerActivity,
  submitFeedback,
  venueDecision,
} from './api';
import type { Activity, Role, User, Workspace } from './types';

const roleLabels: Record<Role, string> = {
  COMMITTEE: '团委管理员',
  ORGANIZER: '社团负责人',
  STUDENT: '学生',
  VENUE: '场地管理员',
  LEADER: '校领导',
};

const demoAccounts: Array<{ username: string; label: string }> = [
  { username: 'committee', label: '团委管理员' },
  { username: 'club', label: '社团负责人' },
  { username: 'student', label: '学生' },
  { username: 'venue', label: '场地管理员' },
  { username: 'leader', label: '校领导' },
];

const categories = ['学术科技', '文化艺术', '体育运动', '志愿服务', '职业发展'];
const years = ['', '大一', '大二', '大三', '大四', '研究生'];

function errorText(error: unknown) {
  if (axios.isAxiosError(error)) {
    return error.response?.data?.message ?? error.response?.data?.error ?? '请求失败，请稍后重试。';
  }
  return error instanceof Error ? error.message : '请求失败，请稍后重试。';
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat('zh-CN', {
    month: 'numeric',
    day: 'numeric',
    weekday: 'short',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value));
}

function formatRange(activity: Activity) {
  return `${formatDate(activity.startAt)} – ${new Intl.DateTimeFormat('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(activity.endAt))}`;
}

function dateTimeLocal(daysFromNow: number, hour: number) {
  const value = new Date(Date.now() + daysFromNow * 24 * 60 * 60 * 1000);
  value.setHours(hour, 0, 0, 0);
  const pad = (part: number) => String(part).padStart(2, '0');
  return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}T${pad(value.getHours())}:00`;
}

function statusLabel(value: string) {
  const labels: Record<string, string> = {
    OPEN: '报名中',
    RUNNING: '进行中',
    ENDED: '已结束',
    CANCELLED: '已取消',
    DRAFT: '草稿',
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    REGISTERED: '已报名',
    WAITING: '候补中',
    CHECKED_IN: '已签到',
  };
  return labels[value] ?? value;
}

function StatusPill({ value }: { value: string }) {
  const tone = ['APPROVED', 'OPEN', 'REGISTERED', 'CHECKED_IN'].includes(value)
    ? 'positive'
    : ['REJECTED', 'CANCELLED'].includes(value)
      ? 'negative'
      : 'warning';
  return <span className={`pill ${tone}`}>{statusLabel(value)}</span>;
}

function LoginScreen({ onLogin }: { onLogin: (workspace: Workspace) => void }) {
  const [username, setUsername] = useState('student');
  const [password, setPassword] = useState('CampusDemo26!');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      onLogin(await login(username, password));
    } catch (reason) {
      setError(errorText(reason));
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="login-page">
      <section className="login-card">
        <div className="login-intro">
          <span className="brand-mark">校</span>
          <p className="eyebrow">EDU-09 · CAMPUS LIFE</p>
          <h1>校园活动与社团管理平台</h1>
          <p>把社团、场地、报名、签到和活动复盘连接到同一条业务链路。</p>
          <div className="login-flow">
            <span>01 申报</span>
            <span>02 审批</span>
            <span>03 参与</span>
            <span>04 复盘</span>
          </div>
        </div>
        <form className="login-form" onSubmit={submit}>
          <div>
            <p className="eyebrow dark">WELCOME BACK</p>
            <h2>登录平台</h2>
            <p className="muted">选择演示角色，查看对应工作台。</p>
          </div>
          <label>
            账号
            <input value={username} onChange={(event) => setUsername(event.target.value)} autoComplete="username" />
          </label>
          <label>
            密码
            <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" />
          </label>
          {error && <p className="form-error">{error}</p>}
          <button className="button primary wide" disabled={busy}>{busy ? '登录中…' : '登录'}</button>
          <div className="demo-accounts">
            <span className="muted">演示账号</span>
            <div className="account-grid">
              {demoAccounts.map((account) => (
                <button
                  className="account-button"
                  key={account.username}
                  type="button"
                  onClick={() => {
                    setUsername(account.username);
                    setPassword('CampusDemo26!');
                    setError('');
                  }}
                >
                  {account.label}
                </button>
              ))}
            </div>
          </div>
        </form>
      </section>
    </main>
  );
}

function ActivityCard({ activity, onOpen }: { activity: Activity; onOpen: (activity: Activity) => void }) {
  return (
    <article className="activity-card">
      <div className="activity-date">
        <span>{new Date(activity.startAt).toLocaleDateString('zh-CN', { month: 'short' })}</span>
        <strong>{new Date(activity.startAt).getDate()}</strong>
      </div>
      <div className="activity-copy">
        <div className="card-title-line">
          <h3>{activity.title}</h3>
          <StatusPill value={activity.myStatus ?? activity.status} />
        </div>
        <p className="muted">{activity.clubName} · {activity.category}</p>
        <p className="activity-meta">{formatRange(activity)} · {activity.venueName}</p>
        <div className="activity-bottom">
          <span>{activity.registered}/{activity.capacity} 人已报名</span>
          {activity.waitlisted > 0 && <span>{activity.waitlisted} 人候补</span>}
          <button className="text-button" onClick={() => onOpen(activity)}>查看详情 →</button>
        </div>
      </div>
    </article>
  );
}

function ActivityDialog({
  activity,
  user,
  onClose,
  onRefresh,
}: {
  activity: Activity;
  user: User;
  onClose: () => void;
  onRefresh: () => Promise<void>;
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function run(action: () => Promise<unknown>, success: string) {
    setBusy(true);
    setError('');
    try {
      await action();
      window.alert(success);
      await onRefresh();
      onClose();
    } catch (reason) {
      setError(errorText(reason));
    } finally {
      setBusy(false);
    }
  }

  function approval(action: 'project' | 'venue') {
    const approved = window.confirm('确认通过这项申请吗？点击“取消”将按驳回处理。');
    const note = window.prompt('处理意见，可留空。') ?? '';
    const request = action === 'project'
      ? () => projectDecision(activity.id, approved, note)
      : () => venueDecision(activity.id, approved, note);
    void run(request, approved ? '审核已通过。' : '申请已驳回。');
  }

  const isStudent = user.role === 'STUDENT';
  const isOwner = user.role === 'ORGANIZER';
  const canProjectApprove = user.role === 'COMMITTEE' && activity.projectStatus === 'PENDING';
  const canVenueApprove = user.role === 'VENUE' && activity.projectStatus === 'APPROVED' && activity.venueStatus === 'PENDING';
  const canPublish = (isOwner || user.role === 'COMMITTEE') && activity.status === 'DRAFT'
    && activity.projectStatus === 'APPROVED' && activity.venueStatus === 'APPROVED';
  const canRegister = isStudent && activity.status === 'OPEN' && !activity.myStatus;
  const canDrop = isStudent && ['REGISTERED', 'WAITING'].includes(activity.myStatus ?? '');

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="activity-dialog-title">
        <div className="modal-header">
          <div>
            <div className="cluster"><StatusPill value={activity.status} /><span className="category">{activity.category}</span></div>
            <h2 id="activity-dialog-title">{activity.title}</h2>
            <p className="muted">{activity.clubName}</p>
          </div>
          <button className="icon-button" onClick={onClose} aria-label="关闭">×</button>
        </div>
        <div className="modal-body">
          {error && <p className="form-error">{error}</p>}
          <div className="detail-grid">
            <div className="detail-main">
              <p className="detail-lead">{activity.description}</p>
              <div className="detail-facts">
                <div><span>时间</span><strong>{formatRange(activity)}</strong></div>
                <div><span>地点</span><strong>{activity.venueName} · {activity.venueAddress}</strong></div>
                <div><span>名额</span><strong>{activity.registered}/{activity.capacity} 人 · {activity.waitlisted} 人候补</strong></div>
                <div><span>报名要求</span><strong>{activity.audienceGrade || '所有年级'} · {activity.rules}</strong></div>
              </div>
              <div className="detail-section">
                <div className="section-heading"><span>审批状态</span><span className="muted">活动方案</span></div>
                <div className="approval-line"><span>团委立项</span><StatusPill value={activity.projectStatus} /><span>场地预约</span><StatusPill value={activity.venueStatus} /></div>
              </div>
              {activity.safetyPlan && <div className="notice"><strong>安全方案</strong><p>{activity.safetyPlan}</p></div>}
            </div>
            <aside className="detail-aside">
              <div className="aside-stat"><span>报名进度</span><strong>{Math.round((activity.registered / activity.capacity) * 100)}%</strong><progress max={activity.capacity} value={activity.registered} /></div>
              <div className="aside-stat"><span>已签到</span><strong>{activity.checkedIn} 人</strong></div>
              {activity.checkinCode && <div className="code-block"><span>现场签到码</span><strong>{activity.checkinCode}</strong></div>}
            </aside>
          </div>
          <div className="modal-actions">
            {canProjectApprove && <button className="button primary" disabled={busy} onClick={() => approval('project')}>审核立项</button>}
            {canVenueApprove && <button className="button primary" disabled={busy} onClick={() => approval('venue')}>审批场地</button>}
            {canPublish && <button className="button primary" disabled={busy} onClick={() => void run(() => publishActivity(activity.id), '活动已发布。')}>发布活动</button>}
            {canRegister && <button className="button primary" disabled={busy} onClick={() => void run(() => registerActivity(activity.id), '操作成功。')}>{activity.registered >= activity.capacity ? '加入候补' : '报名活动'}</button>}
            {canDrop && <button className="button secondary" disabled={busy} onClick={() => void run(() => dropActivity(activity.id), '已取消报名。')}>取消报名</button>}
            {isOwner && activity.status === 'RUNNING' && !activity.checkinOpen && <button className="button secondary" disabled={busy} onClick={() => void run(async () => {
              const response = await openCheckin(activity.id);
              window.alert(`现场签到码：${response.data.code}`);
            }, '签到已开放。')}>开放签到</button>}
            {isStudent && activity.status === 'RUNNING' && activity.myStatus === 'REGISTERED' && <button className="button primary" disabled={busy} onClick={() => {
              const code = window.prompt('请输入现场签到码。');
              if (code) void run(() => checkin(activity.id, code), '签到成功。');
            }}>输入签到码</button>}
            {isStudent && activity.status === 'ENDED' && activity.myStatus === 'CHECKED_IN' && <button className="button primary" disabled={busy} onClick={() => {
              const rating = Number(window.prompt('请给活动评分，1 到 5 分。', '5'));
              const comment = window.prompt('留下你的活动建议，可留空。') ?? '';
              if (rating >= 1 && rating <= 5) void run(() => submitFeedback(activity.id, rating, comment), '反馈已提交。');
            }}>提交匿名反馈</button>}
            {isStudent && <button className="button secondary" disabled={busy} onClick={() => {
              const question = window.prompt('可以询问活动时间、地点、名额或报名要求。');
              if (question) void run(async () => {
                const response = await askActivity(activity.id, question);
                window.alert(`${response.data.answer}\n\n来源：${response.data.source}`);
              }, '咨询已完成。');
            }}>报名咨询</button>}
          </div>
        </div>
      </section>
    </div>
  );
}

function CreateActivityDialog({
  workspace,
  user,
  onClose,
  onCreated,
}: {
  workspace: Workspace;
  user: User;
  onClose: () => void;
  onCreated: () => Promise<void>;
}) {
  const isCommittee = user.role === 'COMMITTEE';
  const qualifiedClubs = workspace.clubs.filter((club) => ['QUALIFIED', 'EXCELLENT'].includes(club.grade) && club.status === 'APPROVED');
  const [form, setForm] = useState({
    clubId: isCommittee ? '' : qualifiedClubs[0]?.id ?? '',
    title: '',
    category: categories[0],
    description: '',
    rules: '请提前 10 分钟到场。',
    venueId: workspace.venues[0]?.id ?? '',
    startAt: dateTimeLocal(7, 14),
    endAt: dateTimeLocal(7, 16),
    capacity: 20,
    audienceGrade: '',
    safetyPlan: '',
    externalGuests: false,
    budgetTotal: 0,
  });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await createActivity({
        ...form,
        clubId: form.clubId === '' ? null : Number(form.clubId),
        venueId: Number(form.venueId),
        capacity: Number(form.capacity),
        budgetTotal: Number(form.budgetTotal),
        startAt: `${form.startAt}:00`,
        endAt: `${form.endAt}:00`,
      });
      window.alert(isCommittee
        ? '校级活动已提交，立案自动通过，等场地管理员审批后即可发布。'
        : '活动方案已提交，等待团委和场地管理员审批。');
      await onCreated();
      onClose();
    } catch (reason) {
      setError(errorText(reason));
    } finally {
      setBusy(false);
    }
  }

  function change(name: string, value: string | number | boolean) {
    setForm((current) => ({ ...current, [name]: value }));
  }

  return (
    <div className="modal-backdrop" role="presentation">
      <section className="modal large-modal" role="dialog" aria-modal="true">
        <div className="modal-header"><div><p className="eyebrow dark">NEW ACTIVITY</p><h2>{isCommittee ? '发布校级活动' : '申报活动'}</h2></div><button className="icon-button" onClick={onClose}>×</button></div>
        <form className="modal-body form-grid" onSubmit={submit}>
          {error && <p className="form-error full-column">{error}</p>}
          {isCommittee
            ? <p className="access-note full-column">以「校团委」名义发布，团委本身就是立项审批方，提交后直接进入场地审批。</p>
            : <label>申报社团<select value={form.clubId} onChange={(event) => change('clubId', event.target.value)} required>{qualifiedClubs.map((club) => <option key={club.id} value={club.id}>{club.name}</option>)}</select></label>}
          <label>活动主题<input value={form.title} onChange={(event) => change('title', event.target.value)} maxLength={100} required /></label>
          <label>活动类型<select value={form.category} onChange={(event) => change('category', event.target.value)}>{categories.map((item) => <option key={item}>{item}</option>)}</select></label>
          <label>活动场地<select value={form.venueId} onChange={(event) => change('venueId', event.target.value)} required>{workspace.venues.map((venue) => <option key={venue.id} value={venue.id}>{venue.name} · {venue.capacity} 人</option>)}</select></label>
          <label>开始时间<input type="datetime-local" value={form.startAt} onChange={(event) => change('startAt', event.target.value)} required /></label>
          <label>结束时间<input type="datetime-local" value={form.endAt} onChange={(event) => change('endAt', event.target.value)} required /></label>
          <label>报名人数<input type="number" min="1" max="2000" value={form.capacity} onChange={(event) => change('capacity', event.target.value)} required /></label>
          <label>报名年级<select value={form.audienceGrade} onChange={(event) => change('audienceGrade', event.target.value)}>{years.map((year) => <option key={year} value={year}>{year || '所有年级'}</option>)}</select></label>
          <label className="full-column">活动说明<textarea value={form.description} onChange={(event) => change('description', event.target.value)} maxLength={3000} required /></label>
          <label className="full-column">报名要求<textarea value={form.rules} onChange={(event) => change('rules', event.target.value)} maxLength={500} required /></label>
          <label className="full-column">安全方案<textarea value={form.safetyPlan} onChange={(event) => change('safetyPlan', event.target.value)} maxLength={2000} placeholder="校外或夜间活动需要填写。" /></label>
          <label>预算金额（元）<input type="number" min="0" step="0.01" value={form.budgetTotal} onChange={(event) => change('budgetTotal', event.target.value)} /></label>
          <label className="checkbox-label"><input type="checkbox" checked={form.externalGuests} onChange={(event) => change('externalGuests', event.target.checked)} /> 有校外人员参加</label>
          <div className="modal-actions full-column"><button type="button" className="button secondary" onClick={onClose}>取消</button><button className="button primary" disabled={busy}>{busy ? '提交中…' : '提交审批'}</button></div>
        </form>
      </section>
    </div>
  );
}

function Sidebar({ current, onChange, user, unread }: { current: string; onChange: (value: string) => void; user: User; unread: number }) {
  const items = [
    ['overview', '工作台'],
    ['activities', '校园活动'],
    ['clubs', '社团档案'],
    ['venues', '场地日历'],
    ['notifications', '站内消息'],
    ...(user.role === 'LEADER' || user.role === 'COMMITTEE' ? [['reports', '统计报表']] : []),
  ];
  return (
    <aside className="sidebar">
      <div className="sidebar-brand"><span className="brand-mark small-mark">校</span><div><strong>校园活动平台</strong><small>EDU-09 · 2026</small></div></div>
      <nav className="sidebar-nav">{items.map(([id, label]) => (
        <button key={id} className={current === id ? 'active' : ''} onClick={() => onChange(id)}>
          <span>{label}</span>
          {id === 'notifications' && unread > 0 && <span className="nav-badge">{unread > 99 ? '99+' : unread}</span>}
        </button>
      ))}</nav>
      <div className="sidebar-foot"><span className="muted">当前身份</span><strong>{roleLabels[user.role]}</strong><small>{user.name}</small></div>
    </aside>
  );
}

function WorkspaceApp({ initial }: { initial: Workspace }) {
  const [workspace, setWorkspace] = useState(initial);
  const [view, setView] = useState('overview');
  const [selected, setSelected] = useState<Activity | null>(null);
  const [createOpen, setCreateOpen] = useState(false);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('');
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');

  async function refresh(): Promise<Workspace | undefined> {
    setRefreshing(true);
    try {
      const next = await getWorkspace();
      setWorkspace(next);
      return next;
    } catch (reason) {
      setError(errorText(reason));
      return undefined;
    } finally {
      setRefreshing(false);
    }
  }

  async function signOut() {
    await logout();
    window.location.reload();
  }

  // 每 30 秒静默拉一次，让新发布的活动和未读消息不用手动刷新就能出现
  useEffect(() => {
    const timer = window.setInterval(() => {
      getWorkspace().then(setWorkspace).catch(() => undefined);
    }, 30000);
    return () => window.clearInterval(timer);
  }, []);

  async function markRead() {
    await markNotificationsRead();
    await refresh();
  }

  const filteredActivities = useMemo(() => workspace.activities.filter((activity) => {
    const text = `${activity.title} ${activity.clubName} ${activity.venueName}`.toLowerCase();
    return (!search || text.includes(search.toLowerCase())) && (!category || activity.category === category);
  }), [workspace.activities, search, category]);

  const pendingActivities = workspace.activities.filter((activity) => (
    (workspace.user.role === 'COMMITTEE' && activity.projectStatus === 'PENDING')
    || (workspace.user.role === 'VENUE' && activity.projectStatus === 'APPROVED' && activity.venueStatus === 'PENDING')
    || (workspace.user.role === 'ORGANIZER' && activity.projectStatus === 'PENDING' && activity.clubId === workspace.clubs.find((club) => club.ownerName === workspace.user.name)?.id)
  ));

  const recommended = workspace.recommendations.length ? workspace.recommendations : workspace.activities.filter((activity) => activity.status === 'OPEN').slice(0, 3);

  const header = {
    overview: ['工作台', '从一个活动开始，串起完整业务流程。'],
    activities: ['校园活动', '查看活动、审批状态和参与情况。'],
    clubs: ['社团档案', '统一管理社团注册、年审和成员。'],
    venues: ['场地日历', '查看场地容量和已占用时段。'],
    notifications: ['站内消息', '活动发布与审批结果会在这里提醒。'],
    reports: ['统计报表', '掌握活动参与和社团运行情况。'],
  }[view as 'overview' | 'activities' | 'clubs' | 'venues' | 'notifications' | 'reports'] ?? ['工作台', ''];

  return (
    <div className="app-shell">
      <Sidebar current={view} onChange={setView} user={workspace.user} unread={workspace.unreadCount} />
      <main className="main-content">
        <header className="topbar">
          <div><span className="eyebrow dark">TUESDAY · 01 DEC 2026</span><strong>{header[0]}</strong></div>
          <div className="topbar-actions"><button className="button subtle" onClick={() => void refresh()} disabled={refreshing}>{refreshing ? '刷新中…' : '刷新数据'}</button><button className="avatar" title="退出登录" onClick={() => void signOut()}>{workspace.user.name.slice(0, 1)}</button></div>
        </header>
        <div className="page-content">
          <div className="page-heading"><div><h1>{header[0]}</h1><p className="muted">{header[1]}</p></div>{(workspace.user.role === 'ORGANIZER' || workspace.user.role === 'COMMITTEE') && <button className="button primary" onClick={() => setCreateOpen(true)}>＋ 发布活动</button>}</div>
          {error && <div className="inline-error">{error}<button onClick={() => setError('')}>×</button></div>}
          {view === 'overview' && <Overview workspace={workspace} pending={pendingActivities} recommended={recommended} onOpen={setSelected} onView={setView} />}
          {view === 'activities' && <ActivitiesPage activities={filteredActivities} search={search} category={category} onSearch={setSearch} onCategory={setCategory} onOpen={setSelected} />}
          {view === 'clubs' && <ClubsPage workspace={workspace} />}
          {view === 'venues' && <VenuesPage workspace={workspace} onOpen={setSelected} />}
          {view === 'notifications' && <NotificationsPage workspace={workspace} onOpen={setSelected} onMarkRead={markRead} />}
          {view === 'reports' && <ReportsPage workspace={workspace} />}
        </div>
      </main>
      {selected && <ActivityDialog activity={selected} user={workspace.user} onClose={() => setSelected(null)} onRefresh={async () => {
        const next = await refresh();
        setSelected(next?.activities.find((item) => item.id === selected.id) ?? null);
      }} />}
      {createOpen && <CreateActivityDialog workspace={workspace} user={workspace.user} onClose={() => setCreateOpen(false)} onCreated={async () => { await refresh(); }} />}
    </div>
  );
}

function Overview({ workspace, pending, recommended, onOpen, onView }: { workspace: Workspace; pending: Activity[]; recommended: Activity[]; onOpen: (activity: Activity) => void; onView: (view: string) => void }) {
  const metrics = [
    ['公开活动', workspace.stats.publishedActivities, '本学期已发布'],
    ['报名进行中', workspace.stats.openActivities, '可报名活动'],
    ['待处理方案', workspace.stats.pendingActivities, '需要你的审批'],
    ['报名人次', workspace.stats.registeredCount, '当前有效报名'],
  ];
  return (
    <>
      <section className="metric-grid">{metrics.map(([label, value, note]) => <div className="metric-card" key={label}><span>{label}</span><strong>{value}</strong><small>{note}</small></div>)}</section>
      <div className="content-grid">
        <section className="panel wide-panel"><div className="panel-heading"><div><span className="eyebrow dark">UPCOMING</span><h2>近期活动</h2></div><button className="text-button" onClick={() => onView('activities')}>查看全部 →</button></div><div className="activity-list">{workspace.activities.filter((activity) => ['OPEN', 'RUNNING'].includes(activity.status)).slice(0, 5).map((activity) => <ActivityCard activity={activity} onOpen={onOpen} key={activity.id} />)}</div></section>
        <section className="panel"><div className="panel-heading"><div><span className="eyebrow dark">FOR YOU</span><h2>推荐活动</h2></div></div><div className="recommendation-list">{recommended.slice(0, 4).map((activity) => <button className="recommendation" key={activity.id} onClick={() => onOpen(activity)}><span className="recommendation-dot">{activity.category.slice(0, 1)}</span><span><strong>{activity.title}</strong><small>{activity.category} · {activity.registered}/{activity.capacity} 人已报名</small></span><span>→</span></button>)}</div></section>
      </div>
      {pending.length > 0 && <section className="panel"><div className="panel-heading"><div><span className="eyebrow dark">ACTION NEEDED</span><h2>待处理事项</h2></div><span className="count-badge">{pending.length}</span></div><div className="pending-list">{pending.map((activity) => <button key={activity.id} className="pending-row" onClick={() => onOpen(activity)}><span><strong>{activity.title}</strong><small>{activity.clubName} · {activity.venueName}</small></span><span className="muted">{workspace.user.role === 'VENUE' ? '等待场地审批' : '等待立项审批'} →</span></button>)}</div></section>}
    </>
  );
}

function ActivitiesPage({ activities, search, category, onSearch, onCategory, onOpen }: { activities: Activity[]; search: string; category: string; onSearch: (value: string) => void; onCategory: (value: string) => void; onOpen: (activity: Activity) => void }) {
  return <section className="panel"><div className="filter-row"><label className="search-field"><span>⌕</span><input placeholder="搜索活动、社团或场地" value={search} onChange={(event) => onSearch(event.target.value)} /></label><select value={category} onChange={(event) => onCategory(event.target.value)}><option value="">全部类型</option>{categories.map((item) => <option key={item}>{item}</option>)}</select></div><div className="activity-list">{activities.map((activity) => <ActivityCard activity={activity} onOpen={onOpen} key={activity.id} />)}{activities.length === 0 && <Empty text="没有匹配的活动。" />}</div></section>;
}

function ClubsPage({ workspace }: { workspace: Workspace }) {
  return <section className="panel"><div className="panel-heading"><div><span className="eyebrow dark">CLUB DIRECTORY</span><h2>社团档案</h2></div><span className="muted">{workspace.clubs.length} 个社团</span></div><div className="club-grid">{workspace.clubs.map((club) => <article className="club-card" key={club.id}><div className="club-symbol">{club.name.slice(0, 1)}</div><div><div className="cluster"><h3>{club.name}</h3><StatusPill value={club.grade} /></div><p className="muted">{club.category} · 指导教师 {club.adviser}</p><p className="club-count">{club.memberCount} 名成员 · 负责人 {club.ownerName}</p></div></article>)}</div></section>;
}

function VenuesPage({ workspace, onOpen }: { workspace: Workspace; onOpen: (activity: Activity) => void }) {
  return <div className="venue-grid">{workspace.venues.map((venue) => <section className="panel venue-card" key={venue.id}><div className="panel-heading"><div><span className="eyebrow dark">VENUE {String(venue.id).padStart(2, '0')}</span><h2>{venue.name}</h2></div><span className="pill positive">{venue.capacity} 人</span></div><p className="muted">{venue.address}</p><div className="venue-hours"><span>开放时间</span><strong>{formatMinutes(venue.openMinute)} – {formatMinutes(venue.closeMinute)}</strong></div><div className="venue-bookings"><span className="muted">已安排活动</span>{workspace.activities.filter((activity) => activity.venueId === venue.id && activity.status !== 'CANCELLED').slice(0, 3).map((activity) => <button key={activity.id} onClick={() => onOpen(activity)}>{activity.title}<small>{formatDate(activity.startAt)}</small></button>)}</div></section>)}</div>;
}

function NotificationsPage({
  workspace,
  onOpen,
  onMarkRead,
}: {
  workspace: Workspace;
  onOpen: (activity: Activity) => void;
  onMarkRead: () => Promise<void>;
}) {
  return (
    <section className="panel">
      <div className="panel-heading">
        <div><span className="eyebrow dark">MESSAGES</span><h2>站内消息（{workspace.unreadCount} 条未读）</h2></div>
        {workspace.unreadCount > 0 && <button className="button secondary" onClick={() => void onMarkRead()}>全部标为已读</button>}
      </div>
      <div className="notice-list">
        {workspace.notifications.length === 0 && <Empty text="暂时没有消息，活动发布后会在这里提醒。" />}
        {workspace.notifications.map((item) => {
          const activity = workspace.activities.find((candidate) => candidate.id === item.activityId);
          return (
            <article className={`notice-item${item.readAt ? '' : ' unread'}`} key={item.id}>
              <span className="notice-dot" aria-hidden="true" />
              <div className="notice-copy">
                <strong>{item.message}</strong>
                <small>{formatDate(item.createdAt)}</small>
              </div>
              {activity && <button className="text-button" onClick={() => onOpen(activity)}>查看活动 →</button>}
            </article>
          );
        })}
      </div>
    </section>
  );
}

function ReportsPage({ workspace }: { workspace: Workspace }) {
  const total = workspace.activities.reduce((sum, activity) => sum + activity.registered, 0);
  const attended = workspace.activities.reduce((sum, activity) => sum + activity.checkedIn, 0);
  const open = workspace.activities.filter((activity) => activity.status === 'OPEN').length;
  return <><section className="metric-grid"><div className="metric-card"><span>活动总数</span><strong>{workspace.activities.length}</strong><small>当前数据范围</small></div><div className="metric-card"><span>报名人次</span><strong>{total}</strong><small>有效报名记录</small></div><div className="metric-card"><span>到场率</span><strong>{total ? `${Math.round((attended / total) * 100)}%` : '—'}</strong><small>已签到 / 已报名</small></div><div className="metric-card"><span>开放活动</span><strong>{open}</strong><small>正在接受报名</small></div></section><section className="panel"><div className="panel-heading"><div><span className="eyebrow dark">ACTIVITY REPORT</span><h2>活动数据明细</h2></div></div><div className="table-wrap"><table><thead><tr><th>活动</th><th>社团</th><th>报名进度</th><th>状态</th><th>时间</th></tr></thead><tbody>{workspace.activities.map((activity) => <tr key={activity.id}><td><strong>{activity.title}</strong><small>{activity.category}</small></td><td>{activity.clubName}</td><td><div className="table-progress"><progress max={activity.capacity} value={activity.registered} /><span>{activity.registered}/{activity.capacity}</span></div></td><td><StatusPill value={activity.status} /></td><td>{formatDate(activity.startAt)}</td></tr>)}</tbody></table></div></section></>;
}

function Empty({ text }: { text: string }) {
  return <div className="empty-state">{text}</div>;
}

function formatMinutes(value: number) {
  return `${String(Math.floor(value / 60)).padStart(2, '0')}:${String(value % 60).padStart(2, '0')}`;
}

export default function App() {
  const [workspace, setWorkspace] = useState<Workspace | null>(null);
  const [loading, setLoading] = useState(true);
  const [serverError, setServerError] = useState('');

  useEffect(() => {
    getWorkspace().then(setWorkspace).catch((reason) => {
      if (axios.isAxiosError(reason) && reason.response?.status !== 401) setServerError(errorText(reason));
    }).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loading-screen"><span className="brand-mark">校</span><p>正在连接校园活动平台…</p></div>;
  if (!workspace) return <><LoginScreen onLogin={setWorkspace} />{serverError && <div className="server-error">{serverError}</div>}</>;
  return <WorkspaceApp initial={workspace} />;
}
