# include <bits/stdc++.h>
using namespace std;
typedef long long ll;
 
# define int long long
# define For(i, n) for(int i=0; i<n; i++)
# define Fori(i, n) for(int i=1; i<=n; i++)
# define Each(x, v) for(auto x : v)

void solve() {
    int n; cin >> n;
    int a, b, c;
    cin >> a >> b >> c;
    int sum = a + b + c;
    
    int rest = n % sum;
    int ans = n / sum * 3;

    if (rest <= 0) {
        cout << ans << endl;
        return;
    }
    rest -= a;
    if (rest <= 0) {
        cout << ans + 1 << endl;
        return;
    }
    rest -= b;
    if (rest <= 0) {
        cout << ans + 2 << endl;
        return;
    }
    cout << ans + 3<< endl;

}

signed main(){
    ios_base :: sync_with_stdio(false);
    int t; cin >> t;
    while(t--){
      solve();
    }
  }

