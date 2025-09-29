# include <bits/stdc++.h>
using namespace std;
typedef long long ll;
 
# define int long long
# define For(i, n) for(int i=0; i<n; i++)
# define Fori(i, n) for(int i=1; i<=n; i++)
# define Each(x, v) for(auto x : v)

void solve() {
    int n; cin >> n;
    int ans = 0;
    for(int i = 0; i < n; i++) {
      int x;
      cin >> x;
      ans += x;
    }
    cout << ans - n + 1 << endl;
}

signed main(){
    ios_base :: sync_with_stdio(false);
    int t; cin >> t;
    while(t--){
      solve();
    }
  }

