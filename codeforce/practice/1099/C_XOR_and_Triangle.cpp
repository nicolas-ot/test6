# include <bits/stdc++.h>
using namespace std;
typedef long long ll;
 
# define int long long
# define For(i, n) for(int i=0; i<n; i++)
# define Fori(i, n) for(int i=1; i<=n; i++)
# define Each(x, v) for(auto x : v)

void solve() {
    int t; cin >> t;
    int ori = t, ans = t, shr = 0, startDigit = t % 2;
    bool found = false;
    t /= 2;

    while (t > 0)
    {
        if (startDigit - t % 2) {
            found = true;

            break;
        }
        t /= 2;
        shr++;
    }

    if (!found || t == 1) {
        cout << -1 << endl;
        return;
    }
    startDigit *= 2;

    ans += (1 - startDigit) <<  shr;
    ans += (startDigit - 1) << (shr + 1);

    if (ans > ori) {
        ans = ori ^ ans;
    }

    cout << ans << endl;

}

signed main(){
    ios_base :: sync_with_stdio(false);
    int t; cin >> t;
    while(t--){
      solve();
    }
  }

