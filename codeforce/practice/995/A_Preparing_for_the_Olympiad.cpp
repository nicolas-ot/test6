# include <bits/stdc++.h>
using namespace std;
typedef long long ll;
 
# define int long long
# define For(i, n) for(int i=0; i<n; i++)
# define Fori(i, n) for(int i=1; i<=n; i++)
# define Each(x, v) for(auto x : v)

void solve() {
    int n; cin >> n;
    int a[n], b[n];

    For(x, n) {
        cin >> a[x];
    }

    For(x, n) {
        cin >> b[x];
    }

    int ans = 0;
    for (int x = 1; x < n; x++) {
        if (a[x - 1] > b[x]) ans += a[x - 1] > b[x];
    }
    ans += a[n - 1];
    cout << ans << endl;
}

signed main(){
    ios_base :: sync_with_stdio(false);
    int t; cin >> t;
    while(t--){
      solve();
    }
  }

