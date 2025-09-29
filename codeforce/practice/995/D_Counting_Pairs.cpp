# include <bits/stdc++.h>
using namespace std;
typedef long long ll;
 
# define int long long
# define For(i, n) for(int i=0; i<n; i++)
# define Fori(i, n) for(int i=1; i<=n; i++)
# define Each(x, v) for(auto x : v)

void solve() {
    int n, x, y; cin >> n >> x >> y;
    int a[n];
    int sum = 0;

    For(x, n) {
        cin >> a[x];
        sum += a[x];
    }

    sort(a, a + n);
    
    int ans = 0;
    For(x, n) {   
        int l = x + 1, r = n -1, mid = (l + r) / 2;
        int curSum = sum - a[x], left = -1;

        while (l < r)
        {
            if(curSum - a[mid] > x) {
                l = mid + 1;
            } else if (curSum - a[mid] == x) {
                
            } 
            else {
                r = mid;
            }
        }

        if (curSum - a[r] > x) {
            break;
        }

        left = r;

        l = r; r = n - 1; mid = (l + r) / 2;

        while (l < r)
        {
            if(curSum - a[mid] > y) {
                r = mid - 1;
            } else {
                l = mid;
            }
        }

        if (curSum - a[l] > y) {
            break;
        }
        ans += l - left + 1;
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

