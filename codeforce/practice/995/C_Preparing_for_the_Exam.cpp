# include <bits/stdc++.h>
using namespace std;
typedef long long ll;
 
# define int long long
# define For(i, n) for(int i=0; i<n; i++)
# define Fori(i, n) for(int i=1; i<=n; i++)
# define Each(x, v) for(auto x : v)

void solve() {
    int n, m, k; cin >> n >> m >> k;
     
    int a[m], q[k];

    For(x, m) cin >> a[x];
    For(x, k) cin >> q[x];

    if (k == n) {cout << string(m, '1') << endl; return;}
    else if (k < n - 1) {cout << string(m, '0') << endl; return;}

    int fail = -1;
    For(x, k) {
        if (x + 1 != q[x]) {
            fail = x + 1;
            break;
        }
    }
    if (fail == -1) fail = n;

    For(x, m) { 
        if (a[x] == fail) cout << 1;
        else cout << 0;
    }
    cout << endl;
}

signed main(){
    ios_base :: sync_with_stdio(false);
    int t; cin >> t;
    while(t--){
      solve();
    }
  }

