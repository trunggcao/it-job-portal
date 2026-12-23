# TÀI LIỆU SRS / SDD — IT JOB PORTAL

## Mục lục
1. [Danh sách User Story và Acceptance Criteria (`US-01` – `US-22`)](#1-danh-sách-user-story-và-acceptance-criteria)
2. [Quy tắc nghiệp vụ — Business Rules (`BR-01` – `BR-17`)](#2-quy-tắc-nghiệp-vụ-business-rules)
3. [Từ điển dữ liệu (`tbl_*`)](#3-từ-điển-dữ-liệu)
4. [Yêu cầu phi chức năng (`NFR-01` – `NFR-05`)](#4-yêu-cầu-phi-chức-năng)
5. [Sơ đồ lớp (Class Diagram)](#5-sơ-đồ-lớp-class-diagram)
6. [Sơ đồ ngữ cảnh (Context Diagram)](#6-sơ-đồ-ngữ-cảnh-context-diagram)
7. [Sơ đồ thành phần (Component Diagram)](#7-sơ-đồ-thành-phần-component-diagram)
8. [Lược đồ tuần tự (Sequence Diagrams)](#8-lược-đồ-tuần-tự-sequence-diagrams)
9. [Kiến trúc hệ thống & Lý do lựa chọn công nghệ](#9-kiến-trúc-hệ-thống--lý-do-lựa-chọn-công-nghệ)
10. [Sơ đồ triển khai hệ thống (Deployment Diagram)](#10-sơ-đồ-triển-khai-hệ-thống-deployment-diagram)

---

## 1. Danh sách User Story và Acceptance Criteria

| Mã | User story | Acceptance criteria |
| :---: | :--- | :--- |
| **US-01** | Là người dùng mới, tôi muốn đăng ký tài khoản với vai trò Ứng viên hoặc Nhà tuyển dụng và kích hoạt qua email để bảo đảm địa chỉ email thuộc quyền sở hữu của tôi. | **AC-01.1:** Email đã tồn tại trong hệ thống hoặc tự chọn vai trò Quản trị viên thì bị từ chối đăng ký.<br>**AC-01.2:** Tài khoản hợp lệ được tạo ở trạng thái chưa kích hoạt (chưa được xác thực) với số điểm ban đầu bằng 0 và hệ thống gửi liên kết kích hoạt qua email.<br>**AC-01.3:** Nhấn đúng liên kết kích hoạt hợp lệ thì tài khoản chuyển sang trạng thái đã kích hoạt để sử dụng; liên kết sai hoặc không tồn tại sẽ bị từ chối. |
| **US-02** | Là người dùng đã kích hoạt tài khoản, tôi muốn đăng nhập bằng email/mật khẩu và xem thông tin cá nhân để truy cập đúng các chức năng theo vai trò của mình. | **AC-02.1:** Tài khoản chưa được kích hoạt, sai email hoặc sai mật khẩu đều bị từ chối đăng nhập.<br>**AC-02.2:** Thông tin hợp lệ cho phép người dùng đăng nhập thành công.<br>**AC-02.3:** Khi xem thông tin cá nhân, người dùng chỉ xem được hồ sơ của chính mình và không bao giờ hiển thị mật khẩu. |
| **US-03** | Là Nhà tuyển dụng, tôi muốn tạo hồ sơ công ty để có thông tin doanh nghiệp hợp lệ trước khi đăng tin tuyển dụng. | **AC-03.1:** Chỉ tài khoản Nhà tuyển dụng mới tạo được hồ sơ công ty và mỗi Nhà tuyển dụng chỉ sở hữu tối đa 1 công ty.<br>**AC-03.2:** Nếu tải lên 1 ảnh logo hợp lệ, hệ thống lưu ảnh đại diện cho công ty; nếu không tải ảnh thì để trống.<br>**AC-03.3:** Công ty mới tạo mặc định ở trạng thái chưa được xác thực. |
| **US-04** | Là Nhà tuyển dụng, tôi muốn cập nhật hồ sơ công ty của mình để giữ thông tin doanh nghiệp luôn chính xác. | **AC-04.1:** Chỉ chủ sở hữu công ty mới được cập nhật thông tin công ty của mình; mọi tác động lên công ty của người khác đều bị từ chối.<br>**AC-04.2:** Sau khi cập nhật thành công, thông tin mới được lưu và hiển thị ngay; hệ thống không cho phép xóa hồ sơ công ty. |
| **US-05** | Là Khách hoặc người dùng, tôi muốn xem danh sách công ty, tìm theo tên và xem số việc làm đang mở của từng công ty để tìm hiểu nhà tuyển dụng phù hợp. | **AC-05.1:** Người dùng chưa đăng nhập vẫn xem được danh sách công ty, tìm kiếm theo tên và xem trang chi tiết công ty.<br>**AC-05.2:** Số lượng việc làm hiển thị trên mỗi công ty chỉ đếm những tin đang mở công khai và chưa quá ngày kết thúc. |
| **US-06** | Là Nhà tuyển dụng, tôi muốn nộp mã số thuế kèm nhiều ảnh giấy phép kinh doanh để công ty được xác thực uy tín. | **AC-06.1:** Chỉ chủ sở hữu công ty mới nộp được hồ sơ xác thực và được tải lên tối đa 10 ảnh giấy phép hợp lệ.<br>**AC-06.2:** Mỗi lần nộp tạo một yêu cầu chờ duyệt mới mà không ghi đè lịch sử các lần nộp trước.<br>**AC-06.3:** Nhà tuyển dụng xem được toàn bộ lịch sử nộp hồ sơ xác thực của công ty mình. |
| **US-07** | Là Quản trị viên, tôi muốn xem danh sách xác thực công ty phân trang để phê duyệt hoặc từ chối (kèm lý do) nhằm kiểm soát tính hợp pháp của doanh nghiệp. | **AC-07.1:** Quản trị viên xem được danh sách hồ sơ xác thực có phân trang.<br>**AC-07.2:** Khi duyệt, công ty chuyển sang trạng thái hoạt động ngay trong cùng giao dịch và hệ thống gửi thông báo chấp nhận tới Nhà tuyển dụng.<br>**AC-07.3:** Khi từ chối, công ty bị chuyển về trạng thái chưa hoạt động, bắt buộc lưu lý do từ chối và gửi thông báo kèm lý do cho Nhà tuyển dụng. |
| **US-08** | Là Nhà tuyển dụng, tôi muốn đăng tin tuyển dụng có cấu trúc và thanh toán bằng điểm tích lũy để tìm ứng viên IT phù hợp. | **AC-08.1:** Phí đăng tin là 200 điểm cho mỗi tháng hiệu lực (tối thiểu 1 tháng); nếu không đủ điểm, hệ thống từ chối tạo tin và báo rõ số điểm hiện có và số điểm cần.<br>**AC-08.2:** Khi đủ điểm, hệ thống trừ điểm chính xác, tạo tin ở trạng thái chờ duyệt (chưa hiển thị công khai), lưu tạm kỹ năng bổ sung (nếu có) và trả về số điểm đã trừ cùng số điểm còn lại.<br>**AC-08.3:** Thiếu thông tin bắt buộc, chọn sai cấp bậc/hình thức làm việc hoặc ngày kết thúc trước ngày bắt đầu đều bị từ chối và báo lỗi rõ ràng. |
| **US-09** | Là Nhà tuyển dụng, tôi muốn xem toàn bộ tin tuyển dụng của công ty mình, chỉnh sửa, gia hạn hoặc đóng tin trước thời hạn để chủ động quản lý chiến dịch tuyển dụng. | **AC-09.1:** Nhà tuyển dụng xem được toàn bộ danh sách tin thuộc công ty mình; chỉ chủ sở hữu tin mới sửa, gia hạn hoặc đóng được tin đó.<br>**AC-09.2:** Gia hạn vượt số tháng đã thanh toán trước đó sẽ trừ thêm điểm cho mỗi tháng tăng thêm; nếu bổ sung kỹ năng mới ngoài danh mục khi sửa, tin sẽ quay về trạng thái chờ duyệt lại.<br>**AC-09.3:** Đóng tin trước hạn sẽ chuyển tin sang trạng thái đã đóng để ngừng nhận hồ sơ (không áp dụng với tin đã đóng, đã hết hạn hoặc bị từ chối). |
| **US-10** | Là Ứng viên, tôi muốn tạo hồ sơ năng lực, bật/tắt trạng thái tìm việc và quản lý dự án cá nhân (kèm liên kết dự án) để thể hiện năng lực với nhà tuyển dụng. | **AC-10.1:** Mỗi Ứng viên chỉ có 1 hồ sơ năng lực gồm tiêu đề, số năm kinh nghiệm, kỹ năng và trạng thái sẵn sàng tìm việc.<br>**AC-10.2:** Ứng viên thêm, sửa, xóa được các dự án cá nhân (kèm danh sách đường dẫn dự án, có thể bỏ trống) thuộc hồ sơ của mình.<br>**AC-10.3:** Khi tắt trạng thái sẵn sàng tìm việc, hồ sơ sẽ không xuất hiện trong kết quả tìm kiếm của Nhà tuyển dụng. |
| **US-11** | Là Nhà tuyển dụng, tôi muốn tìm kiếm hồ sơ ứng viên theo tiêu đề, kỹ năng và kinh nghiệm tối thiểu để tìm nhân sự phù hợp. | **AC-11.1:** Kết quả phân trang chỉ trả về các hồ sơ đang bật trạng thái sẵn sàng tìm việc và khớp với điều kiện lọc.<br>**AC-11.2:** Khi Nhà tuyển dụng chưa mở khóa hồ sơ, họ tên, email và toàn bộ đường dẫn dự án của ứng viên đều bị che mờ. |
| **US-12** | Là Khách hoặc Ứng viên, tôi muốn xem danh sách tin đang mở phân trang và tìm kiếm theo từ khóa, địa điểm, cấp bậc, hình thức làm việc để chọn vị trí phù hợp. | **AC-12.1:** Danh sách việc làm công khai và kết quả tìm kiếm phân trang chỉ hiển thị các tin đang mở và còn hạn.<br>**AC-12.2:** Mỗi tin hiển thị kèm ảnh logo công ty (để trống nếu công ty chưa có ảnh) và tổng số lượt đã ứng tuyển.<br>**AC-12.3:** Tin quá ngày kết thúc được hệ thống tự động chuyển sang trạng thái hết hạn. |
| **US-13** | Là Ứng viên, tôi muốn nộp CV định dạng PDF vào một tin tuyển dụng đang mở để ứng tuyển vị trí mong muốn. | **AC-13.1:** Chỉ tài khoản đã đăng nhập mới nộp được đơn và chỉ áp dụng với tin đang mở còn hạn (tin chờ duyệt, đã đóng, bị từ chối hoặc hết hạn đều bị từ chối).<br>**AC-13.2:** Hệ thống từ chối tệp không phải PDF; hồ sơ hợp lệ được tạo ở trạng thái chờ xử lý với email tự động lấy từ tài khoản đang đăng nhập.<br>**AC-13.3:** Sau khi nộp thành công, hệ thống gửi email xác nhận cho Ứng viên và gửi thông báo cho Nhà tuyển dụng. |
| **US-14** | Là Ứng viên, tôi muốn xem danh sách các tin tuyển dụng mình đã ứng tuyển có phân trang để theo dõi tiến độ xét duyệt hồ sơ. | **AC-14.1:** Hệ thống trả về danh sách phân trang các đơn ứng tuyển của chính tài khoản đang đăng nhập theo thứ tự mới nhất trước, hiển thị kèm đường dẫn CV, trạng thái xử lý hiện tại và thời gian nộp. |
| **US-15** | Là Nhà tuyển dụng, tôi muốn xem danh sách CV đã nộp vào từng tin và tải tệp CV PDF của ứng viên để đánh giá hồ sơ. | **AC-15.1:** Nhà tuyển dụng xem được danh sách hồ sơ ứng tuyển theo từng tin.<br>**AC-15.2:** Chỉ Nhà tuyển dụng sở hữu tin tuyển dụng mới tải được tệp CV PDF của tin đó.<br>**AC-15.3:** Khi tải CV đang ở trạng thái chờ xử lý, hệ thống tự động chuyển hồ sơ sang trạng thái đang xem xét và thông báo cho Ứng viên; các lần tải lại sau không phát thông báo trùng. |
| **US-16** | Là Nhà tuyển dụng, tôi muốn mua gói điểm qua cổng thanh toán Stripe và kiểm tra kết quả giao dịch để có điểm đăng tin và mở khóa ứng viên. | **AC-16.1:** Chỉ các gói điểm đang hoạt động mới được phép mua; khi khởi tạo thanh toán, hệ thống chuyển sang trang thanh toán Stripe nhưng chưa cộng điểm ngay.<br>**AC-16.2:** Điểm chỉ được cộng đúng 1 lần duy nhất cho mỗi giao dịch sau khi Stripe xác nhận thanh toán thành công (qua thông báo xác nhận hợp lệ từ Stripe hoặc khi kiểm tra kết quả giao dịch sau thanh toán). |
| **US-17** | Là Nhà tuyển dụng, tôi muốn dùng điểm để mở khóa hồ sơ ứng viên nhằm xem đầy đủ thông tin liên hệ và đường dẫn dự án. | **AC-17.1:** Nếu số điểm hiện có nhỏ hơn 15 điểm, hệ thống từ chối mở khóa và thông báo cần nạp thêm điểm.<br>**AC-17.2:** Khi đủ điểm, hệ thống trừ đúng 15 điểm, ghi nhận quyền đã mở khóa và hiển thị đầy đủ thông tin liên hệ cùng đường dẫn dự án.<br>**AC-17.3:** Nếu hồ sơ đã mở khóa trước đó thì không trừ điểm thêm lần nữa. |
| **US-18** | Là Nhà tuyển dụng, tôi muốn gửi lời mời liên hệ trực tiếp cho ứng viên. | **AC-18.1:** Chỉ Nhà tuyển dụng có công ty hợp lệ mới gửi được lời mời liên hệ tới tài khoản Ứng viên; email phản hồi luôn lấy cố định từ tài khoản Nhà tuyển dụng đang đăng nhập.<br>**AC-18.2:** Sau khi lưu thành công, hệ thống gửi email và thông báo tức thì tới Ứng viên. |
| **US-19** | Là Ứng viên hoặc Nhà tuyển dụng, tôi muốn nhận thông báo tức thì và xem/đánh dấu đã đọc thông báo để không bỏ lỡ cập nhật tuyển dụng quan trọng. | **AC-19.1:** Chỉ người dùng đã xác thực hợp lệ mới nhận được thông báo tức thì trên kênh riêng của mình và chỉ phát sau khi nghiệp vụ gốc hoàn tất thành công.<br>**AC-19.2:** Thông báo luôn được lưu lại dù người nhận không trực tuyến; hệ thống hiển thị danh sách mới nhất trước và tổng số thông báo chưa đọc.<br>**AC-19.3:** Đánh dấu đã đọc một thông báo hoặc tất cả thông báo chỉ áp dụng với thông báo của chính mình và cập nhật giảm số lượng chưa đọc tương ứng. |
| **US-20** | Là Quản trị viên, tôi muốn quản lý danh mục và bài viết Blog, còn người dùng muốn đọc và tìm kiếm bài viết đã xuất bản để cập nhật kiến thức nghề nghiệp IT. | **AC-20.1:** Chỉ Quản trị viên mới tạo, sửa, xóa danh mục hoặc bài viết, chuyển trạng thái xuất bản/ẩn và xem toàn bộ danh sách quản trị có phân trang (mỗi bài viết phải thuộc một danh mục).<br>**AC-20.2:** Trang công khai hỗ trợ lọc theo danh mục, tìm theo từ khóa và chỉ hiển thị những bài viết đã được xuất bản. |
| **US-21** | Là Quản trị viên, tôi muốn xem danh sách tin tuyển dụng chờ duyệt để phê duyệt (đồng thời chuẩn hóa kỹ năng mới) hoặc từ chối kèm lý do. | **AC-21.1:** Quản trị viên xem được danh sách tin tuyển dụng phân trang toàn hệ thống hoặc lọc riêng các tin đang chờ duyệt; không được duyệt tin đã đóng hoặc quá hạn.<br>**AC-21.2:** Khi duyệt tin hợp lệ, các kỹ năng ngoài danh mục được đối chiếu (không phân biệt chữ hoa/thường) để dùng lại kỹ năng có sẵn hoặc thêm mới vào danh mục gốc, gắn vào tin, xóa dữ liệu tạm, mở công khai tin và thông báo cho Nhà tuyển dụng.<br>**AC-21.3:** Khi từ chối, tin không được mở công khai và hệ thống gửi thông báo kèm lý do cho Nhà tuyển dụng. |
| **US-22** | Là Quản trị viên, tôi muốn quản lý người dùng, gói thanh toán, danh mục kỹ năng và theo dõi lịch sử giao dịch để vận hành hệ thống ổn định. | **AC-22.1:** Quản trị viên tra cứu được người dùng theo tên hoặc email có phân trang (không hiển thị mật khẩu) và xem lịch sử giao dịch thanh toán có phân trang.<br>**AC-22.2:** Quản trị viên tạo, chỉnh sửa và bật/tắt trạng thái các gói điểm (gói đã có giao dịch vẫn giữ lại để đối soát).<br>**AC-22.3:** Quản trị viên thêm, sửa kỹ năng bảo đảm tên không bị trùng; người dùng xem và tìm kiếm được danh sách kỹ năng. |

---

## 2. Quy tắc nghiệp vụ (Business Rules)

| Mã | Quy tắc |
| :---: | :--- |
| **BR-01** | Mỗi địa chỉ email chỉ được gắn với tối đa một tài khoản; người dùng tự đăng ký chỉ được chọn vai trò Ứng viên (Candidate) hoặc Nhà tuyển dụng (Employer), không được tự gán vai trò Quản trị viên (Admin). |
| **BR-02** | Tài khoản mới tạo có trạng thái chưa kích hoạt và 0 điểm; chỉ tài khoản đã kích hoạt qua liên kết email mới được đăng nhập. |
| **BR-03** | Chỉ Nhà tuyển dụng mới được tạo công ty và mỗi Nhà tuyển dụng chỉ sở hữu duy nhất một công ty. |
| **BR-04** | Công ty mới tạo mặc định ở trạng thái chưa xác thực cho đến khi được Quản trị viên phê duyệt; chỉ Nhà tuyển dụng sở hữu công ty mới được gửi hồ sơ xác thực công ty của mình. |
| **BR-05** | Khi Quản trị viên duyệt hoặc từ chối xác thực công ty, trạng thái hoạt động của công ty phải cập nhật đồng bộ trong cùng giao dịch; nếu từ chối phải nêu lý do và vô hiệu hóa công ty cho tới khi có hồ sơ mới được chấp nhận. |
| **BR-06** | Đăng tin tuyển dụng mới tốn 200 điểm/tháng hiệu lực (tối thiểu 1 tháng, làm tròn lên theo tháng lịch) và gia hạn thêm tháng phải trừ phần điểm chênh lệch; tin mới luôn khởi tạo ở trạng thái chờ duyệt. |
| **BR-07** | Chỉ Nhà tuyển dụng sở hữu công ty mới được tạo, chỉnh sửa, xóa hoặc đóng sớm tin tuyển dụng của công ty mình; khi cập nhật mà bổ sung kỹ năng mới (`otherSkills`), tin phải quay về chờ Quản trị viên duyệt lại. |
| **BR-08** | Tin tuyển dụng chỉ được mở công khai sau khi Quản trị viên phê duyệt, đồng thời chuẩn hóa (`otherSkills`) vào danh mục kỹ năng gốc (tên kỹ năng là duy nhất); không được phê duyệt lại tin đã đóng hoặc đã quá hạn. |
| **BR-09** | Chỉ các tin ở trạng thái mở công khai và chưa quá ngày kết thúc mới hiển thị để Ứng viên tìm kiếm và ứng tuyển; tin quá ngày kết thúc tự động chuyển thành hết hạn, và tin đã đóng không tiếp nhận thêm hồ sơ. |
| **BR-10** | Mỗi Ứng viên chỉ sở hữu duy nhất một hồ sơ năng lực, tự bật/tắt trạng thái sẵn sàng tìm việc (`Open To Work`) và quản lý dự án của mình; chỉ hồ sơ bật trạng thái sẵn sàng tìm việc mới xuất hiện khi Nhà tuyển dụng tìm kiếm. |
| **BR-11** | Thông tin liên hệ và đường dẫn dự án của ứng viên bị che mờ với Nhà tuyển dụng chưa mở khóa; mỗi cặp Nhà tuyển dụng – Hồ sơ chỉ mở khóa một lần. |
| **BR-12** | Ứng viên phải đăng nhập mới được nộp CV vào tin đang mở, email đơn ứng tuyển tự động lấy theo tài khoản đang đăng nhập, và Ứng viên chỉ xem được lịch sử ứng tuyển của chính mình. |
| **BR-13** | Chỉ Nhà tuyển dụng sở hữu tin tuyển dụng mới được xem danh sách CV của tin đó; khi tải CV do Ứng viên gửi, hệ thống tự chuyển sang Đã xem và chỉ gửi thông báo ở lần chuyển đầu tiên này. |
| **BR-14** | Chỉ các gói điểm đang hoạt động mới được mua (gói đã có giao dịch chỉ được ngừng bán chứ không xóa mất lịch sử đối soát); điểm chỉ được cộng khi Stripe xác nhận thanh toán thành công (qua Webhook) và mỗi mã phiên giao dịch chỉ được cộng điểm một lần duy nhất. |
| **BR-15** | Chỉ Nhà tuyển dụng sở hữu công ty hợp lệ mới được gửi lời mời liên hệ tới Ứng viên; địa chỉ email phản hồi luôn lấy cố định theo tài khoản HR đang đăng nhập. |
| **BR-16** | Thông báo luôn được lưu vào cơ sở dữ liệu trước khi đẩy realtime đích danh qua WebSocket sau khi giao dịch nghiệp vụ gốc thành công; người dùng chỉ được xem và đánh dấu đã đọc thông báo của chính mình. |
| **BR-17** | Chỉ Quản trị viên mới có quyền quản lý danh mục/bài viết Blog (bài chưa xuất bản không hiển thị công khai), quản lý gói thanh toán, tra cứu danh sách người dùng toàn hệ thống và xem lịch sử giao dịch thanh toán. |

---

## 3. Từ điển dữ liệu

Cơ sở dữ liệu quan hệ **MySQL (`defaultdb`)** gồm **15 bảng thực thể chính** (`tbl_*`) và **5 bảng phụ** lưu quan hệ nhiều–nhiều hoặc danh sách giá trị.

### 3.1. Thực thể `User` (`tbl_users`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng (`AUTO_INCREMENT`) |
| `full_name` | `VARCHAR(255)` | Họ và tên hiển thị của người dùng |
| `email` | `VARCHAR(255)` | Email đăng nhập; duy nhất (`UNIQUE`) |
| `password` | `VARCHAR(255)` | Mật khẩu đã băm bằng BCrypt |
| `profile_image_url` | `VARCHAR(255)` | Đường dẫn ảnh đại diện (tùy chọn) |
| `is_active` | `BOOLEAN` | Trạng thái kích hoạt email; mặc định `false` khi tạo mới |
| `activation_token` | `VARCHAR(255)` | Mã UUID dùng xác nhận tài khoản qua email |
| `points` | `INTEGER` | Số dư điểm của nhà tuyển dụng; mặc định `0` |
| `role` | `ENUM` | `ROLE_CANDIDATE`, `ROLE_EMPLOYER`, `ROLE_ADMIN`; bắt buộc, mặc định `ROLE_CANDIDATE` |
| `created_at` | `DATETIME` | Thời điểm tạo tài khoản |
| `updated_at` | `DATETIME` | Thời điểm cập nhật gần nhất |

### 3.2. Thực thể `Company` (`tbl_companies`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `employer_id` | `BIGINT` | Khóa ngoại tới User; duy nhất (`UNIQUE`, mỗi nhà tuyển dụng tối đa 1 công ty) |
| `company_name` | `VARCHAR(255)` | Tên công ty; bắt buộc, tối đa `200` ký tự ở DTO |
| `website` | `VARCHAR(255)` | Website công ty; tối đa `255` ký tự |
| `description` | `MEDIUMTEXT` | Mô tả giới thiệu công ty; bắt buộc |
| `address` | `VARCHAR(255)` | Địa chỉ công ty; bắt buộc, tối đa `255` ký tự |
| `logo_url` | `VARCHAR(255)` | URL ảnh logo công ty trên Cloudinary |
| `active` | `BOOLEAN` | Đã được Quản trị viên xác thực hay chưa; mặc định `false` |
| `is_deleted` | `BOOLEAN` | Cờ xóa mềm (`@SQLDelete` / `@SQLRestriction`); mặc định `false` |
| `created_at` | `DATETIME` | Thời điểm tạo hồ sơ công ty |
| `updated_at` | `DATETIME` | Thời điểm cập nhật gần nhất |

### 3.3. Thực thể `CompanyVerification` (`tbl_company_verifications`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `company_id` | `BIGINT` | Khóa ngoại tới Company; bắt buộc (`NOT NULL`) |
| `tax_code` | `VARCHAR(255)` | Mã số thuế doanh nghiệp; bắt buộc |
| `business_license_url` | `VARCHAR(255)` | URL ảnh giấy phép kinh doanh chính trên Cloudinary |
| `status` | `ENUM` | `PENDING`, `APPROVED`, `REJECTED` |
| `reject_reason` | `VARCHAR(255)` | Lý do từ chối do Quản trị viên nhập |
| `created_at` | `DATETIME` | Thời điểm gửi yêu cầu xác thực |

### 3.4. Thực thể `Job` (`tbl_jobs`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `company_id` | `BIGINT` | Khóa ngoại tới Company; công ty đăng tuyển (phải ở trạng thái đã xác thực) |
| `name` | `VARCHAR(255)` | Tiêu đề tin tuyển dụng; bắt buộc, tối đa `200` ký tự |
| `location` | `VARCHAR(255)` | Địa điểm làm việc; bắt buộc, tối đa `255` ký tự |
| `salary` | `DOUBLE` | Mức lương; giá trị `≥ 0.0` |
| `level` | `VARCHAR(32)` (`ENUM`) | `INTERN`, `FRESHER`, `JUNIOR`; bắt buộc |
| `type_job` | `VARCHAR(32)` (`ENUM`) | `FULL_TIME`, `PART_TIME`, `REMOTE`, `HYBRID`; bắt buộc |
| `description` | `MEDIUMTEXT` | Mô tả công việc; bắt buộc |
| `requirement` | `MEDIUMTEXT` | Yêu cầu năng lực; bắt buộc |
| `start_date` | `DATE` | Ngày bắt đầu nhận hồ sơ; bắt buộc |
| `end_date` | `DATE` | Hạn cuối nhận hồ sơ; bắt buộc, thỏa `end_date ≥ start_date` |
| `status` | `VARCHAR(32)` (`ENUM`) | `PENDING`, `OPEN`, `CLOSED`, `EXPIRED`, `REJECTED` |
| `is_active` | `BOOLEAN` | Cờ tin đang hiển thị nhận hồ sơ (`true` khi `status = OPEN`) |
| `created_at` | `DATETIME` | Thời điểm tạo tin |
| `updated_at` | `DATETIME` | Thời điểm cập nhật gần nhất |

### 3.5. Thực thể `Skill` (`tbl_skills`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `name` | `VARCHAR(255)` | Tên kỹ năng chuẩn hóa (ví dụ: Java, ReactJS, MySQL) |
| `created_at` | `DATETIME` | Thời điểm tạo kỹ năng |
| `updated_at` | `DATETIME` | Thời điểm cập nhật gần nhất |

### 3.6. Thực thể `CandidateProfile` (`tbl_candidate_profiles`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `user_id` | `BIGINT` | Khóa ngoại tới User; duy nhất (`UNIQUE`, mỗi ứng viên 1 hồ sơ) |
| `title` | `VARCHAR(255)` | Vị trí/tiêu đề nghề nghiệp; bắt buộc, tối đa `150` ký tự |
| `years_of_experience` | `INTEGER` | Số năm kinh nghiệm; bắt buộc, trong khoảng `0` đến `60` |
| `is_open_to_work` | `BOOLEAN` | Trạng thái cho phép nhà tuyển dụng tìm kiếm hồ sơ; mặc định `false` |
| `created_at` | `DATETIME` | Thời điểm tạo hồ sơ |
| `updated_at` | `DATETIME` | Thời điểm cập nhật gần nhất |

### 3.7. Thực thể `Project` (`tbl_projects`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `profile_id` | `BIGINT` | Khóa ngoại tới CandidateProfile |
| `project_name` | `VARCHAR(255)` | Tên đồ án / dự án cá nhân |
| `start_date` | `DATE` | Ngày bắt đầu dự án |
| `end_date` | `DATE` | Ngày kết thúc dự án |
| `description` | `TEXT` | Mô tả bài toán, vai trò và kết quả cá nhân |

### 3.8. Thực thể `Resume` (`tbl_resumes`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `user_id` | `BIGINT` | Khóa ngoại tới User; ứng viên nộp hồ sơ |
| `job_id` | `BIGINT` | Khóa ngoại tới Job; tin tuyển dụng được ứng tuyển |
| `email` | `VARCHAR(255)` | Email ứng viên tại thời điểm ứng tuyển |
| `url` | `VARCHAR(255)` | Đường dẫn tệp CV PDF trên Cloudinary |
| `status` | `ENUM` | `PENDING`, `REVIEWING`, `APPROVED`, `REJECTED` |
| `created_at` | `DATETIME` | Thời điểm nộp hồ sơ |
| `updated_at` | `DATETIME` | Thời điểm cập nhật trạng thái gần nhất |

### 3.9. Thực thể `ProfileUnlock` (`tbl_profile_unlocks`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `employer_id` | `BIGINT` | ID tài khoản nhà tuyển dụng (User); bắt buộc (`NOT NULL`) |
| `profile_id` | `BIGINT` | ID hồ sơ ứng viên (CandidateProfile); bắt buộc; cặp `(employer_id, profile_id)` duy nhất (`UNIQUE`) |
| `unlocked_at` | `DATETIME` | Thời điểm mở khóa hồ sơ (trừ `15` điểm/lần mở khóa mới) |

### 3.10. Thực thể `CandidateContact` (`tbl_candidate_contacts`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `company_id` | `BIGINT` | Khóa ngoại tới Company; bắt buộc (`NOT NULL`) |
| `hr_user_id` | `BIGINT` | Khóa ngoại tới User; nhà tuyển dụng gửi liên hệ, bắt buộc |
| `candidate_id` | `BIGINT` | Khóa ngoại tới User; ứng viên nhận liên hệ, bắt buộc |
| `subject` | `VARCHAR(255)` | Tiêu đề email liên hệ; bắt buộc |
| `message` | `TEXT` | Nội dung thư mời/trao đổi; bắt buộc |
| `contact_email` | `VARCHAR(150)` | Email nhận phản hồi của nhà tuyển dụng; bắt buộc |
| `created_at` | `DATETIME` | Thời điểm gửi liên hệ |

### 3.11. Thực thể `PaymentPackage` (`tbl_payment_packages`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `name` | `VARCHAR(255)` | Tên gói điểm; bắt buộc, tối đa `100` ký tự |
| `points` | `INTEGER` | Số điểm cộng khi mua gói; bắt buộc, `≥ 1` |
| `price` | `DECIMAL(38,2)` | Giá bán gói điểm; bắt buộc, `> 0.0` |
| `is_active` | `BOOLEAN` | Cờ mở bán gói; mặc định `true` |
| `created_at` | `DATETIME` | Thời điểm tạo gói |
| `updated_at` | `DATETIME` | Thời điểm cập nhật gói |

### 3.12. Thực thể `PaymentTransaction` (`tbl_payment_transactions`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `user_id` | `BIGINT` | Khóa ngoại tới User; bắt buộc (`NOT NULL`) |
| `package_id` | `BIGINT` | Khóa ngoại tới PaymentPackage; bắt buộc (`NOT NULL`) |
| `stripe_session_id` | `VARCHAR(255)` | Mã phiên Stripe Checkout; bắt buộc và duy nhất (`UNIQUE`) để chống cộng trùng điểm |
| `package_name` | `VARCHAR(255)` | Tên gói điểm lưu snapshot tại thời điểm mua |
| `points_awarded` | `INTEGER` | Số điểm đã cộng vào tài khoản |
| `amount` | `DECIMAL(38,2)` | Số tiền thanh toán thực tế |
| `currency` | `VARCHAR(255)` | Đơn vị tiền tệ (ví dụ: `vnd`) |
| `status` | `ENUM` | Trạng thái giao dịch (ví dụ: `SUCCESS`) |
| `created_at` | `DATETIME` | Thời điểm ghi nhận giao dịch |

### 3.13. Thực thể `Notification` (`tbl_notifications`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `recipient_id` | `BIGINT` | Khóa ngoại tới User; người nhận thông báo, bắt buộc |
| `type` | `VARCHAR(64)` (`ENUM`) | `JOB_APPLICATION`, `RESUME_REVIEWING`, `CANDIDATE_CONTACT`, `JOB_APPROVED`, `JOB_REJECTED`, `COMPANY_VERIFICATION_APPROVED`, `COMPANY_VERIFICATION_REJECTED`; bắt buộc |
| `title` | `VARCHAR(255)` | Tiêu đề thông báo; bắt buộc |
| `message` | `TEXT` | Nội dung thông báo; bắt buộc |
| `reference_id` | `BIGINT` | ID đối tượng liên quan (tin tuyển dụng, hồ sơ ứng tuyển, yêu cầu xác thực...) |
| `reference_type` | `VARCHAR(255)` | Loại đối tượng tham chiếu dùng để điều hướng trên giao diện |
| `is_read` | `BOOLEAN` | Trạng thái đã đọc; bắt buộc, mặc định `false` |
| `created_at` | `DATETIME` | Thời điểm tạo thông báo |

### 3.14. Thực thể `BlogCategory` (`tbl_blog_categories`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `category_name` | `VARCHAR(255)` | Tên danh mục bài viết; bắt buộc, tối đa `100` ký tự |

### 3.15. Thực thể `Blog` (`tbl_Blogs`)

| Thuộc tính | Kiểu dữ liệu | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Khóa chính, tự tăng |
| `category_id` | `BIGINT` | Khóa ngoại tới BlogCategory |
| `title` | `VARCHAR(255)` | Tiêu đề bài viết |
| `content` | `TEXT` | Nội dung bài viết |
| `time` | `VARCHAR(255)` | Chuỗi thời gian hiển thị bài viết |
| `published` | `BOOLEAN` | Cờ trạng thái xuất bản |
| `image` | `VARCHAR(255)` | Đường dẫn ảnh minh họa trên Cloudinary |

### 3.16. Các bảng phụ liên kết nhiều–nhiều và danh sách giá trị

| Tên bảng | Các cột | Mô tả và ràng buộc |
| :--- | :--- | :--- |
| `job_skill` | `job_id` (`BIGINT`), `skill_id` (`BIGINT`) | Liên kết N–N giữa Job và Skill |
| `tbl_job_other_skills` | `job_id` (`BIGINT`), `skill_name` (`VARCHAR(100)`) | Lưu kỹ năng mới do nhà tuyển dụng nhập thêm trước khi Admin duyệt tin |
| `tbl_profile_skills` | `profile_id` (`BIGINT`), `skill_id` (`BIGINT`) | Liên kết N–N giữa CandidateProfile và Skill |
| `tbl_project_links` | `project_id` (`BIGINT`), `link_url` (`VARCHAR(500)`) | Lưu danh sách liên kết GitHub/demo của từng `Project` |
| `tbl_company_verification_files` | `verification_id` (`BIGINT`), `file_url` (`VARCHAR(500)`) | Lưu danh sách ảnh giấy phép kinh doanh của từng `CompanyVerification` |

---

## 4. Yêu cầu phi chức năng

### Bảng 3.3. Yêu cầu phi chức năng định lượng (`NFR-01` – `NFR-05`)

| Mã | Nhóm | Yêu cầu |
| :---: | :--- | :--- |
| **NFR-01** | **Hiệu năng** | **Phân trang & Thời gian phản hồi tìm kiếm:** Các danh sách dữ liệu lớn (tin tuyển dụng, công ty, hồ sơ ứng viên, đơn ứng tuyển, yêu cầu xác thực, bài viết, giao dịch thanh toán) đều áp dụng phân trang phía máy chủ giúp kết quả tìm kiếm/lọc việc làm hiển thị trong **≤ 3 giây** và tải các trang nghiệp vụ chính dưới **1,5 giây** trong điều kiện dịch vụ đang hoạt động ổn định.<br>**Tích hợp dịch vụ ngoài & Thông báo Realtime (WebSocket):** Các tác vụ gọi dịch vụ ngoài qua HTTPS (gửi email qua Brevo API, tạo phiên thanh toán Stripe, tải tệp lên Cloudinary) và đẩy thông báo WebSocket tới người dùng đang trực tuyến phản hồi nhanh trong điều kiện mạng ổn định. |
| **NFR-02** | **Độ tin cậy giao dịch và Kiểm soát dữ liệu** | **Chống cộng trùng giao dịch thanh toán (Idempotency):** Các luồng xác nhận thanh toán Stripe đều kiểm tra mã phiên thanh toán Stripe duy nhất trước khi cộng điểm, đảm bảo mỗi phiên thanh toán thành công chỉ cộng điểm và ghi nhận giao dịch đúng **1 lần**; đồng thời các thao tác trừ điểm đăng tin và mở khóa hồ sơ thực thi trong cùng một giao dịch để tránh sai lệch số dư.<br>**Kiểm tra hợp lệ dữ liệu & Giới hạn tệp tải lên:** Dữ liệu đầu vào được kiểm tra ràng buộc và trả phản hồi lỗi; tệp tải lên phải kiểm tra giới hạn dung lượng và kiểm tra đúng định dạng trước khi đẩy lên Cloudinary.<br>**Tự động hóa đóng tin hết hạn:** Hệ thống tự động kiểm tra và chuyển các tin tuyển dụng đã qua hạn khi khởi động ứng dụng và theo lịch định kỳ. |
| **NFR-03** | **Bảo mật** | **Mã hóa mật khẩu & Che dữ liệu nhạy cảm:** 100% mật khẩu người dùng được băm bằng **BCrypt** trước khi lưu trữ; thông tin liên hệ và liên kết dự án của ứng viên được che mờ cho đến khi Nhà tuyển dụng mở khóa hồ sơ.<br>**Xác thực phiên:** Sử dụng **JWT ký bằng thuật toán HS512**; mọi kết nối WebSocket bắt buộc xác thực JWT hợp lệ.<br>**Phân quyền & Bảo vệ giao dịch:** Áp dụng kiểm soát truy cập theo vai trò (**RBAC**) và kiểm tra quyền sở hữu tài nguyên ở tầng service; xác thực **100% webhook Stripe** bằng chữ ký `Stripe-Signature` và quản lý toàn bộ khóa bí mật qua biến môi trường. |
| **NFR-04** | **Toàn vẹn dữ liệu** | **Bảo toàn thông báo & Chống mất dữ liệu:** 100% thông báo phải được lưu bền vững vào cơ sở dữ liệu trước khi đẩy WebSocket; thông báo realtime chỉ được phát hành sau khi transaction DB commit thành công, đảm bảo không phát thông báo sai khi giao dịch lỗi và người dùng offline vẫn đọc lại được 100% lịch sử. |
| **NFR-05** | **Khả năng bảo trì** | **Kiến trúc chuẩn hóa:** Tách biệt rõ các tầng xử lý (notification, xác thực WebSocket, duyệt công ty,...) và chuẩn hóa DTO đầu ra để dễ dàng mở rộng hoặc tách module về sau. |

---

## 5. Sơ đồ lớp (Class Diagram)

```mermaid
classDiagram
    direction TB

    %% ===== CORE ENTITIES =====
    class User {
        +id : Long
        +fullName : String
        +email : String
        +password : String
        +profileImageUrl : String
        +isActive : Boolean
        +activationToken : String
        +points : Integer
        +role : EUserRole
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class Company {
        +id : Long
        +companyName : String
        +website : String
        +description : String
        +address : String
        +logoUrl : String
        +isDeleted : boolean
        +active : boolean
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class CompanyVerification {
        +id : Long
        +status : Estatus
        +taxCode : String
        +businessLicenseUrl : String
        +businessLicenseUrls : List~String~
        +rejectReason : String
        +createdAt : LocalDateTime
    }

    class Job {
        +id : Long
        +name : String
        +location : String
        +salary : Double
        +level : EJobLevel
        +status : EJobStatus
        +typeJob : ETypeJob
        +description : String
        +requirement : String
        +otherSkills : List~String~
        +startDate : LocalDate
        +endDate : LocalDate
        +isActive : boolean
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class Resume {
        +id : Long
        +email : String
        +url : String
        +status : Estatus
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class CandidateProfile {
        +id : Long
        +title : String
        +yearsOfExperience : Integer
        +isOpenToWork : Boolean
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class Project {
        +id : Long
        +projectName : String
        +startDate : LocalDate
        +endDate : LocalDate
        +description : String
        +linkProjects : List~String~
    }

    class Skill {
        +id : Long
        +name : String
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class ProfileUnlock {
        +id : Long
        +employerId : Long
        +profileId : Long
        +unlockedAt : LocalDateTime
    }

    class CandidateContact {
        +id : Long
        +subject : String
        +message : String
        +contactEmail : String
        +createdAt : LocalDateTime
    }

    class Notification {
        +id : Long
        +type : NotificationType
        +title : String
        +message : String
        +referenceId : Long
        +referenceType : String
        +isRead : boolean
        +createdAt : LocalDateTime
    }

    class PaymentPackage {
        +id : Long
        +name : String
        +points : Integer
        +price : BigDecimal
        +isActive : Boolean
        +createdAt : LocalDateTime
        +updatedAt : LocalDateTime
    }

    class PaymentTransaction {
        +id : Long
        +stripeSessionId : String
        +packageName : String
        +pointsAwarded : Integer
        +amount : BigDecimal
        +currency : String
        +status : Estatus
        +createdAt : LocalDateTime
    }

    class BlogCategory {
        +id : Long
        +categoryName : String
    }

    class Blog {
        +id : Long
        +title : String
        +content : String
        +time : String
        +published : boolean
        +image : String
    }

    %% ===== RELATIONSHIPS (1-WAY CLEAN FLOW) =====
    User "1" --> "0..1" Company
    User "1" *-- "0..1" CandidateProfile
    User "1" --> "*" Resume
    User "1" --> "*" Notification
    User "1" --> "*" PaymentTransaction
    User "1" --> "*" CandidateContact

    Company "1" *-- "*" CompanyVerification
    Company "1" --> "*" Job
    Company "1" --> "*" CandidateContact

    Job "1" --> "*" Resume
    Job "*" o-- "*" Skill

    CandidateProfile "1" *-- "*" Project
    CandidateProfile "*" o-- "*" Skill
    CandidateProfile "1" ..> "*" ProfileUnlock

    PaymentPackage "1" --> "*" PaymentTransaction
    BlogCategory "1" --> "*" Blog

    %% ===== ENUM DEPENDENCIES =====
    User ..> EUserRole
    Job ..> EJobLevel
    Job ..> EJobStatus
    Job ..> ETypeJob
    Resume ..> Estatus
    CompanyVerification ..> Estatus
    PaymentTransaction ..> Estatus
    Notification ..> NotificationType

    %% ===== ENUMERATIONS =====
    class EUserRole {
        <<enumeration>>
        ROLE_CANDIDATE
        ROLE_EMPLOYER
        ROLE_ADMIN
    }

    class Estatus {
        <<enumeration>>
        PENDING
        REVIEWING
        APPROVED
        REJECTED
        SUCCESS
    }

    class EJobLevel {
        <<enumeration>>
        INTERN
        FRESHER
        JUNIOR
    }

    class EJobStatus {
        <<enumeration>>
        PENDING
        OPEN
        CLOSED
        EXPIRED
        REJECTED
    }

    class ETypeJob {
        <<enumeration>>
        FULL_TIME
        PART_TIME
        REMOTE
        HYBRID
    }

    class NotificationType {
        <<enumeration>>
        JOB_APPLICATION
        RESUME_REVIEWING
        CANDIDATE_CONTACT
        JOB_APPROVED
        JOB_REJECTED
        COMPANY_VERIFICATION_APPROVED
        COMPANY_VERIFICATION_REJECTED
    }
```

---

## 6. Sơ đồ ngữ cảnh (Context Diagram)

Sơ đồ ngữ cảnh (System Context Diagram) mô tả ranh giới hệ thống **IT Job Portal** cùng các tác nhân người dùng (Actors) ở bên trái và hệ thống trung tâm cùng các dịch vụ bên ngoài (External Systems) ở bên phải.

```mermaid
flowchart LR
    Candidate["Ứng viên (Candidate)"]
    Employer["Nhà tuyển dụng (Employer)"]
    Admin["Quản trị viên (Admin)"]

    System(("Hệ thống IT Job Portal"))

    Stripe["Cổng thanh toán Stripe"]
    Cloudinary["Lưu trữ tệp Cloudinary"]
    EmailSvc["Dịch vụ Email (Gmail SMTP)"]

    Candidate <-->|"Gửi: Hồ sơ, dự án, CV PDF / Nhận: Việc làm, Blog, liên hệ, thông báo"| System
    Employer <-->|"Gửi: Công ty, xác thực, tin, mở khóa, mua điểm / Nhận: CV PDF, kết quả, thông báo"| System
    Admin <-->|"Gửi: Duyệt công ty, duyệt tin, Blog, kỹ năng, gói / Nhận: Chờ duyệt, giao dịch"| System

    System <-->|"Yêu cầu Checkout & tra cứu / Webhook & kết quả thanh toán"| Stripe
    System <-->|"Upload & tải logo, giấy phép, CV PDF / URL & dữ liệu tệp"| Cloudinary
    System <-->|"Gửi mail kích hoạt, ứng tuyển, liên hệ / Trạng thái gửi"| EmailSvc
```

---

## 7. Sơ đồ thành phần (Component Diagram)

Sơ đồ thành phần (Component Diagram) mô tả kiến trúc các thành phần bên trong **Frontend (ReactJS + Bootstrap)**, **Backend (Spring Boot)** và kết nối tới **Hạ tầng & Dịch vụ ngoài** theo mã nguồn hiện tại của dự án.

```mermaid
flowchart TB
    subgraph FE["Frontend (ReactJS + Bootstrap)"]
        direction LR
        UI["Giao diện người dùng (Candidate / Employer / Admin)"]
        WSClient["STOMP / SockJS Client"]
    end

    subgraph BE["Backend (Spring Boot - Layered Monolith)"]
        direction TB
        Auth["Auth & Security (JWT HS512 / OAuth2 / RBAC)"]
        WS["WebSocket (STOMP / SockJS Broker)"]

        subgraph Modules["Core Business Modules"]
            direction LR
            Payment["Payment, Points & Profile Unlock"]
            CompanyVerify["Company & Verification"]
            JobApp["Job, Candidate, CV PDF & Contact"]
            UserBlog["User, Skill, Blog & Admin"]
        end

        Notif["Notification Service (DB + afterCommit WS Dispatcher)"]
    end

    subgraph EXT["Hạ tầng & Dịch vụ ngoài"]
        direction LR
        Stripe["Stripe (Checkout & Webhook)"]
        Cloud["Cloudinary (Logo, Giấy phép, CV PDF)"]
        Mail["Gmail SMTP (EmailService)"]
        DB[("MySQL (itjobportal)")]
    end

    %% ─── Frontend <-> Backend ───
    UI -->|"REST API + Bearer JWT"| Auth
    WSClient <-->|"STOMP + JWT"| WS

    %% ─── Internal Routing ───
    Auth --> Modules
    Auth --> Notif

    %% ─── Notification Flows ───
    CompanyVerify -->|"Duyệt / Từ chối Công ty"| Notif
    JobApp -->|"Apply / Review CV / Contact / Duyệt Job"| Notif
    Notif -->|"Push /user/queue/notifications"| WS

    %% ─── Data & External Services (căn thẳng từ trái sang phải) ───
    Payment <-->|"Checkout, Status & Webhook"| Stripe
    Modules -->|"Logo, Giấy phép, CV PDF"| Cloud
    Modules -->|"Kích hoạt, ứng tuyển, liên hệ"| Mail
    Modules -->|"JPA / Hibernate"| DB
    Notif -->|"JPA / Hibernate"| DB
```

---

## 8. Lược đồ tuần tự (Sequence Diagrams)

### 8.1. Đăng ký tài khoản (US-01)

```mermaid
sequenceDiagram
    actor Guest as Khách
    participant UI as Giao diện UI
    participant Ctrl as UserController
    participant Svc as UserService
    participant DB as MySQL (tbl_users)
    participant Mail as EmailService (Gmail SMTP)

    Guest->>UI: Nhập thông tin đăng ký
    UI->>Ctrl: POST /register (fullName, email, password, role)
    Ctrl->>Svc: registerUser(userDTO)
    Svc->>DB: Kiểm tra email tồn tại & lưu User (BCrypt, isActive=false, points=0, activationToken)
    DB-->>Svc: savedUser
    Svc->>Mail: Gửi email chứa link kích hoạt (?token=...)
    Svc-->>Ctrl: UserDTO
    Ctrl-->>UI: 201 Created
    UI-->>Guest: Hiển thị yêu cầu kích hoạt tài khoản qua email
```

### 8.2. Kích hoạt tài khoản (US-01)

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant UI as Giao diện UI
    participant Ctrl as UserController
    participant Svc as UserService
    participant DB as MySQL (tbl_users)

    User->>UI: Mở liên kết kích hoạt tài khoản
    UI->>Ctrl: GET /activate?token=...
    Ctrl->>Svc: activeUser(token)
    Svc->>DB: findByActivationToken(token)
    alt Token hợp lệ
        DB-->>Svc: User
        Svc->>DB: Cập nhật isActive=true
        Svc-->>Ctrl: true
        Ctrl-->>UI: 200 "Profile activated success."
        UI-->>User: Hiển thị kích hoạt thành công
    else Token không tồn tại
        DB-->>Svc: Empty
        Svc-->>Ctrl: false
        Ctrl-->>UI: 404 "Ativation token not found or already used."
        UI-->>User: Hiển thị thông báo liên kết không hợp lệ
    end
```

### 8.3. Đăng nhập (US-02)

```mermaid
sequenceDiagram
    actor User as Candidate / Employer / Admin
    participant UI as Giao diện UI
    participant Ctrl as UserController
    participant Svc as UserService
    participant AuthMgr as AuthenticationManager
    participant JwtSvc as JwtService

    User->>UI: Nhập email & mật khẩu
    UI->>Ctrl: POST /login (email, password)
    Ctrl->>Svc: isAccountActive(email)
    alt Tài khoản chưa kích hoạt
        Svc-->>Ctrl: false
        Ctrl-->>UI: 403 "Account is not active..."
        UI-->>User: Hiển thị tài khoản chưa kích hoạt
    else Tài khoản đã kích hoạt
        Svc-->>Ctrl: true
        Ctrl->>Svc: authenticateAndGenerateToke(authDTO)
        Svc->>AuthMgr: authenticate(email, password)
        alt Sai email hoặc mật khẩu
            AuthMgr-->>Svc: Exception
            Ctrl-->>UI: 400 "Invalid email or password"
            UI-->>User: Hiển thị thông tin đăng nhập không chính xác
        else Xác thực thành công
            AuthMgr-->>Svc: OK
            Svc->>JwtSvc: generateAccessToken(authDTO)
            JwtSvc-->>Svc: JWT (HS512, 30 phút)
            Svc-->>Ctrl: Map(token, user)
            Ctrl-->>UI: 200 { token, user }
            UI-->>User: Lưu phiên đăng nhập & chuyển trang theo vai trò
        end
    end
```

### 8.4. Tạo công ty (US-03)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as CompanyController
    participant Svc as CompanyService
    participant UserSvc as UserService
    participant Cloud as CloudinaryService
    participant DB as MySQL (tbl_companies)

    Employer->>UI: Nhập form & chọn ảnh logo công ty
    UI->>Ctrl: POST /companies (multipart/form-data hoặc JSON)
    Ctrl->>Svc: createCompany(companyDTO, logoFile)
    Svc->>UserSvc: resolveEmployerForCreate / getCurrentUser()
    UserSvc-->>Svc: employer
    Svc->>Svc: Kiểm tra ROLE_EMPLOYER & chưa sở hữu Company
    opt Có upload ảnh logo
        Svc->>Cloud: uploadImage(logoFile, "company_logos")
        Cloud-->>Svc: logoUrl (https://...)
    end
    Svc->>DB: Lưu Company (logoUrl hoặc null, active=false, isDeleted=false)
    DB-->>Svc: savedCompany
    Svc-->>Ctrl: CompanyDTO
    Ctrl-->>UI: 201 Created
    UI-->>Employer: Hiển thị tạo công ty thành công
```

### 8.5. Employer nộp hồ sơ xác thực Công ty (US-06)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as CompanyVerificationController
    participant Svc as CompanyVerificationService
    participant Cloud as CloudinaryService
    participant DB as MySQL (tbl_company_verifications)

    Employer->>UI: Nhập mã số thuế & đính kèm hồ sơ
    UI->>Ctrl: POST /verifications/employer (companyId, taxCode, files[])
    Ctrl->>Svc: createVerificationWithImages(companyId, employerId, taxCode, files)
    Svc->>Cloud: Kiểm tra định dạng ảnh hợp lệ (tối đa 10 ảnh)
    Svc->>DB: validateCompanyOwnership(companyId, requesterId)
    alt Đúng chủ sở hữu công ty
        loop Với mỗi file ảnh hợp lệ
            Svc->>Cloud: uploadFile(file, "company_verifications")
            Cloud-->>Svc: uploadedUrl
        end
        Svc->>DB: Lưu CompanyVerification (status=PENDING, businessLicenseUrls)
        DB-->>Svc: savedVerification
        Svc-->>Ctrl: CompanyVerificationDTO
        Ctrl-->>UI: 201 Created
        UI-->>Employer: Hiển thị gửi xác thực thành công
    else Không có quyền hoặc file không hợp lệ
        Svc-->>Ctrl: ResponseStatusException
        Ctrl-->>UI: 400 / 403 / 404
        UI-->>Employer: Hiển thị lỗi hồ sơ hoặc quyền truy cập
    end
```

### 8.6. Admin duyệt xác thực Công ty (US-07)

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant UI as Giao diện UI
    participant Ctrl as CompanyVerificationController
    participant Svc as CompanyVerificationService
    participant DB as MySQL
    participant NotifSvc as NotificationService

    Admin->>UI: Nhấn duyệt xác thực công ty
    UI->>Ctrl: PUT /verifications/admin/approve-verification/{id}
    Ctrl->>Svc: approveVerification(id)
    Svc->>DB: Tìm Verification & Company
    Svc->>DB: Cập nhật Company.active=true
    Svc->>DB: Cập nhật Verification.status=APPROVED
    Svc->>NotifSvc: notifyEmployerOnVerificationResult(verification, true)
    Svc-->>Ctrl: CompanyVerificationDTO
    Ctrl-->>UI: 200 OK
    UI-->>Admin: Cập nhật trạng thái đã xác thực
```

### 8.7. Admin từ chối xác thực Công ty (US-07)

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant UI as Giao diện UI
    participant Ctrl as CompanyVerificationController
    participant Svc as CompanyVerificationService
    participant DB as MySQL
    participant NotifSvc as NotificationService

    Admin->>UI: Nhập lý do & nhấn từ chối
    UI->>Ctrl: PUT /verifications/admin/reject-verification/{id} (rejectReason)
    Ctrl->>Svc: rejectVerification(id, rejectReason)
    Svc->>DB: Tìm Verification & Company
    Svc->>DB: Cập nhật Company.active=false
    Svc->>DB: Cập nhật status=REJECTED & rejectReason
    Svc->>NotifSvc: notifyEmployerOnVerificationResult(verification, false)
    Svc-->>Ctrl: CompanyVerificationDTO
    Ctrl-->>UI: 200 OK
    UI-->>Admin: Cập nhật trạng thái bị từ chối
```

### 8.8. Tạo Job tuyển dụng (US-08)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as JobController
    participant Svc as JobService
    participant UserSvc as UserService
    participant DB as MySQL (tbl_users, tbl_jobs, tbl_job_other_skills)

    Employer->>UI: Nhập thông tin & kỹ năng cho tin tuyển dụng
    UI->>Ctrl: POST /jobs (name, location, startDate, endDate, skills, otherSkills, ...)
    Ctrl->>Svc: createJob(jobDTO)
    Svc->>UserSvc: getCurrentUser()
    UserSvc-->>Svc: currentEmployer
    Svc->>Svc: calculateBillingMonths(startDate, endDate) (200 điểm/tháng)
    Svc->>DB: deductPointsIfEnough(employerId, requiredPoints)
    alt Không đủ điểm
        DB-->>Svc: updatedRows = 0
        Svc-->>Ctrl: InsufficientPointsException
        Ctrl-->>UI: 400 INSUFFICIENT_POINTS
        UI-->>Employer: Hiển thị số điểm không đủ
    else Đủ điểm
        Svc->>DB: Tìm Company & Skills theo skillIds
        Svc->>Svc: normalizeOtherSkills(otherSkills, skills)
        Svc->>DB: Lưu Job (status=PENDING, isActive=false, skills, otherSkills)
        DB-->>Svc: savedJob
        Svc-->>Ctrl: JobDTO (pointsCharged, remainingPoints)
        Ctrl-->>UI: 201 Created
        UI-->>Employer: Hiển thị tạo tin tuyển dụng thành công
    end
```

### 8.9. Cập nhật Job tuyển dụng (US-09)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as JobController
    participant Svc as JobService
    participant DB as MySQL (tbl_jobs, tbl_users)

    Employer->>UI: Sửa thông tin tin tuyển dụng
    UI->>Ctrl: PUT /jobs/{id} (jobDTO)
    Ctrl->>Svc: updateJob(id, jobDTO)
    Svc->>DB: Tìm Job theo id
    Svc->>Svc: Tính chênh lệch tháng (extraMonths)
    opt extraPoints > 0 (gia hạn thêm tháng)
        Svc->>DB: deductPointsIfEnough(employerId, extraPoints)
    end
    Svc->>DB: Resolve skills & normalizeOtherSkills
    Svc->>Svc: syncStatusOnUpdate(existingJob) (đưa về PENDING nếu có otherSkills hoặc hết hạn/bị từ chối)
    Svc->>DB: Lưu updatedJob
    DB-->>Svc: updatedJob
    Svc-->>Ctrl: JobDTO (pointsCharged, remainingPoints)
    Ctrl-->>UI: 200 OK
    UI-->>Employer: Cập nhật giao diện tin tuyển dụng
```

### 8.10. Admin duyệt hoặc từ chối công việc (US-21)

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant UI as Giao diện UI
    participant Ctrl as AdminController
    participant Svc as JobService
    participant DB as MySQL (tbl_jobs, tbl_skills, tbl_job_other_skills)
    participant NotifSvc as NotificationService

    alt Duyệt Job
        Admin->>UI: Nhấn duyệt tin tuyển dụng
        UI->>Ctrl: PUT /admin/jobs/{id}/approve
        Ctrl->>Svc: approveJob(id)
        Svc->>DB: Kiểm tra Job tồn tại, chưa CLOSED & chưa quá endDate
        opt Job có otherSkills
            loop Với từng tên trong otherSkills
                Svc->>DB: findFirstByNameIgnoreCase(name) hoặc tạo Skill mới trong tbl_skills
                Svc->>Svc: Gắn Skill vào job.skills
            end
            Svc->>Svc: Xóa sạch job.otherSkills
        end
        Svc->>DB: Lưu Job (status=OPEN, isActive=true)
        Svc->>NotifSvc: notifyEmployerOnJobModeration(savedJob, true, null)
        Svc-->>Ctrl: JobDTO
        Ctrl-->>UI: 200 OK
        UI-->>Admin: Cập nhật trạng thái tin đã duyệt
    else Từ chối Job
        Admin->>UI: Nhập lý do & nhấn từ chối
        UI->>Ctrl: PUT /admin/jobs/{id}/reject (rejectReason)
        Ctrl->>Svc: rejectJob(id, rejectReason)
        Svc->>DB: Cập nhật Job (status=REJECTED, isActive=false)
        Svc->>NotifSvc: notifyEmployerOnJobModeration(savedJob, false, rejectReason)
        Svc-->>Ctrl: JobDTO
        Ctrl-->>UI: 200 OK
        UI-->>Admin: Cập nhật trạng thái tin bị từ chối
    end
```

### 8.11. Employer đóng Job trước thời hạn (US-09)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as JobController
    participant Svc as JobService
    participant UserSvc as UserService
    participant DB as MySQL (tbl_jobs)

    Employer->>UI: Nhấn đóng tin tuyển dụng
    UI->>Ctrl: PUT /jobs/{id}/close (hoặc PATCH)
    Ctrl->>Svc: closeJob(id)
    Svc->>UserSvc: getCurrentUser()
    UserSvc-->>Svc: currentEmployer
    Svc->>DB: Tìm Job theo id & kiểm tra quyền sở hữu
    alt Hợp lệ & chưa CLOSED / EXPIRED / REJECTED
        Svc->>DB: Cập nhật status=CLOSED, isActive=false
        DB-->>Svc: savedJob
        Svc-->>Ctrl: JobDTO
        Ctrl-->>UI: 200 OK
        UI-->>Employer: Cập nhật tin đã đóng
    else Không hợp lệ hoặc không có quyền
        Svc-->>Ctrl: ResponseStatusException
        Ctrl-->>UI: 400 / 403 / 404
        UI-->>Employer: Hiển thị thông báo không thể đóng tin
    end
```

### 8.12. Ứng viên ứng tuyển Job (US-13)

```mermaid
sequenceDiagram
    actor Candidate as Ứng viên
    participant UI as Giao diện UI
    participant Ctrl as CandidateResumeController
    participant ResumeSvc as ResumeService
    participant Cloud as CloudinaryService
    participant DB as MySQL (tbl_jobs, tbl_resumes)
    participant Mail as EmailService
    participant NotifSvc as NotificationService

    Candidate->>UI: Chọn CV PDF & nhấn ứng tuyển
    UI->>Ctrl: POST /candidate/resumes/apply/jobs/{jobId} (file PDF)
    Ctrl->>ResumeSvc: createResumeWithPdf(file, jobId)
    ResumeSvc->>ResumeSvc: validatePdfFile(file)
    ResumeSvc->>DB: Tìm Job & validateJobOpenForApplication (OPEN, isActive=true, còn hạn)
    alt Job không mở hoặc đã hết hạn/đóng
        ResumeSvc-->>Ctrl: ResponseStatusException
        Ctrl-->>UI: 400 Bad Request
        UI-->>Candidate: Hiển thị tin không thể ứng tuyển
    else Job đang mở
        ResumeSvc->>Cloud: uploadFile(file, "cvs")
        Cloud-->>ResumeSvc: cvUrl
        ResumeSvc->>DB: Lưu Resume (status=PENDING, user, job)
        DB-->>ResumeSvc: savedResume
        ResumeSvc->>Mail: Gửi email xác nhận ứng tuyển cho Candidate
        ResumeSvc->>NotifSvc: notifyEmployerOnJobApplication(savedResume)
        ResumeSvc-->>Ctrl: ResumeDTO
        Ctrl-->>UI: 201 Created
        UI-->>Candidate: Hiển thị nộp CV thành công
    end
```

### 8.13. Employer tải xuống CV (US-15)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as RecruiterResumeController
    participant ResumeSvc as ResumeService
    participant DB as MySQL (tbl_resumes)
    participant Cloud as Cloudinary / Storage
    participant NotifSvc as NotificationService

    Employer->>UI: Nhấn tải CV ứng viên
    UI->>Ctrl: GET /recruiter/resumes/{id}/download
    Ctrl->>ResumeSvc: downloadCvAndMarkReviewing(id)
    ResumeSvc->>DB: Tìm Resume & kiểm tra Employer sở hữu Job
    ResumeSvc->>Cloud: Tải nội dung file PDF từ resume.url
    Cloud-->>ResumeSvc: byte[] pdfContent
    opt resume.status == PENDING
        ResumeSvc->>DB: Cập nhật status=REVIEWING
        ResumeSvc->>NotifSvc: notifyCandidateOnResumeReviewing(updatedResume)
    end
    ResumeSvc-->>Ctrl: CvDownloadResult(content, fileName)
    Ctrl-->>UI: 200 OK (application/pdf attachment)
    UI-->>Employer: Mở/tải tệp PDF và cập nhật trạng thái
```

### 8.14. Mua gói điểm qua Stripe Checkout (US-16)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as CheckoutController
    participant StripeSvc as StripeService
    participant DB as MySQL (tbl_payment_packages, tbl_payment_transactions)
    participant Stripe as Stripe Payment Gateway

    Employer->>UI: Chọn gói điểm & nhấn thanh toán
    UI->>Ctrl: POST /checkout (packageId, currency, quantity)
    Ctrl->>StripeSvc: checkout(stripeRequest, principal)
    StripeSvc->>DB: Kiểm tra PaymentPackage (isActive=true)
    StripeSvc->>Stripe: Session.create(params + metadata: userId, packageId, points)
    Stripe-->>StripeSvc: sessionId, sessionUrl
    StripeSvc-->>Ctrl: StripeResponse (sessionId, sessionUrl)
    Ctrl-->>UI: 200 { sessionUrl }
    UI-->>Employer: Chuyển sang trang thanh toán Stripe
    Employer->>Stripe: Thanh toán trên trang Stripe Checkout
    Stripe-->>UI: Redirect về /payment/success?session_id=...
    UI-->>Employer: Hiển thị kết quả thanh toán

    UI->>Ctrl: GET /checkout/status?sessionId=...
    Ctrl->>StripeSvc: getCheckoutStatus(sessionId, principal)
    StripeSvc->>DB: Kiểm tra giao dịch theo sessionId
    opt Chưa có trong DB
        StripeSvc->>Stripe: Session.retrieve(sessionId)
        opt paymentStatus == "paid" & status == "complete"
            StripeSvc->>DB: fulfillOrderDirectly(...) (lưu Transaction & cộng điểm)
        end
    end
    StripeSvc-->>Ctrl: PaymentStatusResponse (SUCCESS / PENDING / FAILED, currentPoints)
    Ctrl-->>UI: 200 OK
    UI-->>Employer: Cập nhật số điểm hiện có
```

### 8.15. Xử lý Stripe Webhook cộng điểm (US-16)

```mermaid
sequenceDiagram
    participant Stripe as Stripe Payment Gateway
    participant Ctrl as StripeWebhookController
    participant Svc as PaymentWebhookService
    participant DB as MySQL (tbl_payment_transactions, tbl_users)

    Stripe->>Ctrl: POST /webhooks/stripe (payload + Stripe-Signature)
    Ctrl->>Ctrl: Xác thực chữ ký Webhook.constructEvent(...)
    alt Chữ ký hợp lệ & event checkout.session.completed
        Ctrl->>Svc: fulfillOrderDirectly(sessionId, amount, currency, metadata)
        Svc->>DB: Kiểm tra trùng sessionId & lưu PaymentTransaction (status=SUCCESS)
        Svc->>DB: Cộng pointsAwarded vào User.points
        Ctrl-->>Stripe: 200 "Received"
    else Chữ ký không hợp lệ
        Ctrl-->>Stripe: 400 "Invalid signature"
    end
```

### 8.16. Mở khóa hồ sơ Ứng viên (US-17)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as CandidateProfileController
    participant Svc as CandidateProfileService
    participant DB as MySQL (tbl_users, tbl_profile_unlocks)

    Employer->>UI: Nhấn mở khóa hồ sơ ứng viên
    UI->>Ctrl: POST /candidate/profiles/unlock?employerId=...&profileId=...
    Ctrl->>Svc: unlockProfile(employerId, profileId)
    Svc->>DB: Kiểm tra tồn tại Profile, Employer & ProfileUnlock
    alt Đã mở khóa trước đó
        Svc-->>Ctrl: ResponseStatusException (CONFLICT)
        Ctrl-->>UI: 409 "Profile is already unlocked"
        UI-->>Employer: Hiển thị hồ sơ đã mở khóa
    else Chưa mở khóa
        Svc->>DB: deductPointsIfEnough(employerId, 15)
        alt Không đủ 15 điểm
            DB-->>Svc: updatedRows = 0
            Svc-->>Ctrl: InsufficientPointsException
            Ctrl-->>UI: 400 INSUFFICIENT_POINTS
            UI-->>Employer: Hiển thị thông báo số điểm không đủ
        else Đủ điểm
            Svc->>DB: Lưu ProfileUnlock (employer_id, profile_id)
            Svc-->>Ctrl: remainingPoints
            Ctrl-->>UI: 200 { message, deductedPoints: 15, remainingPoints }
            UI-->>Employer: Cập nhật điểm & hiển thị thông tin ứng viên
        end
    end
```

### 8.17. Employer liên hệ Ứng viên (US-18)

```mermaid
sequenceDiagram
    actor Employer as Nhà tuyển dụng
    participant UI as Giao diện UI
    participant Ctrl as CandidateContactController
    participant Svc as CandidateContactService
    participant UserSvc as UserService
    participant DB as MySQL (tbl_candidate_contacts)
    participant NotifSvc as NotificationService
    participant Mail as EmailService (@Async)

    Employer->>UI: Nhập tiêu đề & nội dung liên hệ
    UI->>Ctrl: POST /contacts (profileId/candidateId, subject, message)
    Ctrl->>Svc: sendContact(request)
    Svc->>UserSvc: getCurrentUser()
    UserSvc-->>Svc: hrUser
    Svc->>DB: Kiểm tra Company của HR & tài khoản Candidate hợp lệ
    Svc->>Svc: Tự động gán contactEmail = hrUser.email
    Svc->>DB: Lưu CandidateContact
    DB-->>Svc: savedContact
    Svc->>NotifSvc: notifyCandidateOnContact(savedContact)
    Note over Svc,Mail: Sau khi DB commit (afterCommit)
    Svc->>Mail: sendEmailAsync(candidateEmail, subject, body)
    Svc-->>Ctrl: CandidateContactResponse
    Ctrl-->>UI: 201 Created
    UI-->>Employer: Hiển thị gửi liên hệ thành công
```

### 8.18. Gửi thông báo Realtime (US-19)

```mermaid
sequenceDiagram
    participant Caller as Service nghiệp vụ (Resume / Job / Contact / Verification)
    participant NotifSvc as NotificationService
    participant DB as MySQL (tbl_notifications)
    participant WS as SimpMessagingTemplate (STOMP)
    actor Recipient as Người nhận (Employer / Candidate Online)
    participant UI as Giao diện UI

    Caller->>NotifSvc: createAndSendNotification(recipient, type, title, message, refId, refType)
    NotifSvc->>DB: Lưu Notification (isRead=false)
    DB-->>NotifSvc: savedNotification
    Note over NotifSvc,WS: Thực thi ở pha afterCommit() khi transaction gốc commit thành công
    NotifSvc->>WS: convertAndSendToUser(recipientEmail, "/queue/notifications", dto)
    opt Người nhận đang online kết nối WebSocket
        WS-->>UI: Đẩy NotificationDTO realtime
        UI-->>Recipient: Cập nhật chuông & danh sách thông báo (JOB_APPLICATION / RESUME_REVIEWING / CANDIDATE_CONTACT / JOB_APPROVED / JOB_REJECTED / COMPANY_VERIFICATION_*)
    end
```

### 8.19. Admin đăng bài Blog mới (US-20)

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant UI as Giao diện UI
    participant Ctrl as AdminBlogController
    participant Svc as BlogService
    participant DB as MySQL (tbl_Blogs, tbl_blog_categories)

    Admin->>UI: Nhập nội dung & chọn danh mục bài viết
    UI->>Ctrl: POST /blogs/admin (title, content, image URL, categoryId, ...)
    Ctrl->>Svc: createBlog(request, request.getImage())
    Svc->>DB: Tìm BlogCategory theo categoryId
    DB-->>Svc: BlogCategory
    Svc->>DB: Lưu Blog (gắn category, mặc định published=false)
    DB-->>Svc: savedBlog
    Svc-->>Ctrl: Blog
    Ctrl-->>UI: 201 Created
    UI-->>Admin: Hiển thị đăng bài thành công
```

### 8.20. Admin Public / Unpublish bài Blog (US-20)

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant UI as Giao diện UI
    participant Ctrl as AdminBlogController
    participant Svc as BlogService
    participant DB as MySQL (tbl_Blogs)

    Admin->>UI: Nhấn Public hoặc Unpublish
    UI->>Ctrl: POST /blogs/admin/{id}/publish?published=true
    Ctrl->>Svc: publishBlog(id, published)
    Svc->>DB: Tìm Blog theo id
    alt Blog tồn tại
        DB-->>Svc: Blog
        Svc->>DB: Cập nhật Blog.published = true/false
        DB-->>Svc: updatedBlog
        Svc-->>Ctrl: Blog
        Ctrl-->>UI: 200 OK
        UI-->>Admin: Cập nhật trạng thái bài viết
    else Không tìm thấy Blog
        Svc-->>Ctrl: RuntimeException
        Ctrl-->>UI: 4xx/5xx Lỗi không tìm thấy
        UI-->>Admin: Hiển thị lỗi không tìm thấy bài viết
    end
```

### 8.21. Xem danh sách Thông báo & Số lượng chưa đọc (US-19)

```mermaid
sequenceDiagram
    actor User as Candidate / Employer
    participant UI as Giao diện UI
    participant Ctrl as NotificationController
    participant Svc as NotificationService
    participant UserSvc as UserService
    participant DB as MySQL (tbl_notifications)

    User->>UI: Mở danh sách thông báo
    UI->>Ctrl: GET /notifications (Bearer JWT)
    Ctrl->>Svc: getMyNotifications()
    Svc->>UserSvc: getCurrentUser()
    UserSvc-->>Svc: currentUser
    Svc->>DB: findByRecipientIdOrderByCreatedAtDesc(userId)
    DB-->>Svc: Danh sách Notification
    Ctrl-->>UI: 200 List NotificationDTO
    UI-->>User: Hiển thị danh sách thông báo

    UI->>Ctrl: GET /notifications/unread-count
    Ctrl->>Svc: getUnreadCount()
    Svc->>UserSvc: getCurrentUser()
    Svc->>DB: countByRecipientIdAndIsReadFalse(userId)
    DB-->>Svc: số lượng chưa đọc
    Ctrl-->>UI: 200 { unreadCount }
    UI-->>User: Cập nhật số thông báo chưa đọc
```

### 8.22. Đánh dấu đã đọc 1 Thông báo (US-19)

```mermaid
sequenceDiagram
    actor User as Candidate / Employer
    participant UI as Giao diện UI
    participant Ctrl as NotificationController
    participant Svc as NotificationService
    participant UserSvc as UserService
    participant DB as MySQL (tbl_notifications)

    User->>UI: Nhấn một thông báo
    UI->>Ctrl: PATCH /notifications/{id}/read (Bearer JWT)
    Ctrl->>Svc: markAsRead(id)
    Svc->>UserSvc: getCurrentUser()
    UserSvc-->>Svc: currentUser
    Svc->>DB: findByIdAndRecipientId(id, userId)
    alt Tìm thấy thông báo thuộc user hiện tại
        DB-->>Svc: Notification
        Svc->>DB: Cập nhật isRead=true (nếu đang false)
        Svc-->>Ctrl: NotificationDTO
        Ctrl-->>UI: 200 OK { isRead: true }
        UI-->>User: Cập nhật trạng thái đã đọc
    else Không tìm thấy
        Svc-->>Ctrl: RuntimeException
        Ctrl-->>UI: 4xx/5xx Lỗi
        UI-->>User: Hiển thị không tìm thấy thông báo
    end
```

### 8.23. Đánh dấu tất cả Thông báo đã đọc (US-19)

```mermaid
sequenceDiagram
    actor User as Candidate / Employer
    participant UI as Giao diện UI
    participant Ctrl as NotificationController
    participant Svc as NotificationService
    participant UserSvc as UserService
    participant DB as MySQL (tbl_notifications)

    User->>UI: Nhấn đánh dấu tất cả đã đọc
    UI->>Ctrl: PATCH /notifications/read-all (Bearer JWT)
    Ctrl->>Svc: markAllAsRead()
    Svc->>UserSvc: getCurrentUser()
    UserSvc-->>Svc: currentUser
    Svc->>DB: markAllAsReadByRecipientId(userId)
    DB-->>Svc: updatedCount
    Svc-->>Ctrl: updatedCount
    Ctrl-->>UI: 200 { updatedCount }
    UI-->>User: Cập nhật giao diện & số chưa đọc
```

---

## 9. Kiến trúc hệ thống & Lý do lựa chọn công nghệ

### 9.1. Kiến trúc tổng thể: Layered Monolith
- **Lựa chọn:** Kiến trúc nguyên khối phân tầng (**Controller => Service => Repository => Entity**) chạy trên **Java 21** và **Spring Boot 4.0.6**.
- **Lý do lựa chọn:**
  - Quy mô dự án ở mức vừa (quản lý việc làm, hồ sơ, xác thực công ty, thanh toán điểm, blog, thông báo) với các thực thể liên kết chặt chẽ (`User`, `Company`, `Job`, `Resume`, `Notification`). Mô hình Monolith giúp triển khai đơn giản, debug nhanh, dễ đảm bảo tính toàn vẹn transaction ACID giữa các nghiệp vụ (ví dụ: duyệt công ty đồng thời cập nhật `Company` + `CompanyVerification` + tạo `Notification`).
- **Các phương án đã cân nhắc:**
  - *Microservices*: Tách riêng Auth Service, Job Service, Payment Service, Notification Service. Loại vì tăng độ phức tạp vận hành (API Gateway, Service Discovery, distributed transaction/Saga), tốn tài nguyên triển khai và không cần thiết khi đội ngũ phát triển nhỏ.

### 9.2. Cơ chế xác thực & phân quyền: Stateless JWT + Spring OAuth2 Resource Server
- **Lựa chọn:** Xác thực phi trạng thái bằng **JWT (HS512, thời hạn 30 phút)** kết hợp **BCrypt** cho mật khẩu và **Spring Security OAuth2 Resource Server**.
- **Lý do lựa chọn:**
  - Phù hợp với kiến trúc tách biệt Frontend và Backend REST API, không phụ thuộc session trên bộ nhớ server nên dễ mở rộng theo chiều ngang.
  - Dùng chung bộ giải mã JWT (`JwtDecoderConfiguration`) cho cả REST API và bước bắt tay STOMP `CONNECT` của WebSocket, đảm bảo đồng nhất cơ chế bảo mật.
- **Các phương án đã cân nhắc:**
  - *Stateful Session / Cookie (JSESSIONID)*: Dễ thu hồi phiên nhưng khó chia sẻ trạng thái khi mở rộng nhiều instance backend và dễ vướng cấu hình CSRF/SameSite giữa các domain/port khác nhau.
  - *Keycloak / OAuth2 Server độc lập*: Mạnh cho hệ thống doanh nghiệp lớn (SSO đa ứng dụng) nhưng dư thừa và nặng nề cho quy mô cổng việc làm đơn lẻ.

### 9.3. Cơ chế thông báo Realtime: WebSocket + STOMP + SockJS + Lưu trữ DB
- **Lựa chọn:** Kết hợp **WebSocket giao thức STOMP** sử dụng **Simple In-Memory Broker** (`/topic`, `/queue`, `/user`), kết hợp lưu vào database.
- **Lý do lựa chọn:**
  - **STOMP** cung cấp sẵn mô hình publish/subscribe và định tuyến theo từng người dùng (`/user/queue/notifications`) dựa trên `Principal`, tránh phải tự quản lý danh sách `WebSocketSession` thủ công như Raw WebSocket.
  - **SockJS** đảm bảo tương thích với trình duyệt hoặc môi trường mạng chặn WebSocket thuần.
  - Kết hợp lưu DB giúp giải quyết bài toán người dùng offline không bị mất thông báo và hỗ trợ đánh dấu đã đọc qua REST API.
- **Các phương án đã cân nhắc:**
  - *HTTP Short Polling (Frontend gọi API định kỳ mỗi 5–10 giây)*: Dễ cài đặt nhưng lãng phí tài nguyên server/DB khi không có thông báo mới và độ trễ cao.
  - *Server-Sent Events (SSE)*: Phù hợp khi chỉ cần server đẩy dữ liệu một chiều xuống trình duyệt (như thông báo), nhưng `EventSource` mặc định của trình duyệt bị hạn chế khi gửi kèm header `Authorization` (JWT) và khó mở rộng cho tính năng chat hai chiều (giữa Ứng viên – Nhà tuyển dụng) sau này.

### 9.4. Cơ sở dữ liệu: MySQL
- **Lựa chọn:** Hệ quản trị cơ sở dữ liệu quan hệ **MySQL**.
- **Lý do lựa chọn:**
  - Dữ liệu của hệ thống có tính quan hệ chặt chẽ (1–1 giữa `User`–`Company`, `User`–`CandidateProfile`; 1–N giữa `Company`–`Job`, `Job`–`Resume`; N–N giữa `Job`–`Skill`, `CandidateProfile`–`Skill`) và cần ràng buộc khóa ngoại, unique constraint (như `employer_id + profile_id` trong `tbl_profile_unlocks`, `stripeSessionId` trong `tbl_payment_transactions`).
- **Các phương án đã cân nhắc:**
  - *NoSQL (MongoDB)*: Linh hoạt schema cho CV/Profile nhưng yếu hơn trong xử lý transaction đa bảng (thanh toán, trừ điểm, mở khóa hồ sơ) và các truy vấn join phức tạp.

---

## 10. Sơ đồ triển khai hệ thống (Deployment Diagram)

### 10.1. Sơ đồ triển khai tổng thể

```mermaid
flowchart LR
    Client["Trình duyệt Web<br/>(Máy tính)"]

    subgraph Vercel["Vercel"]
        FE["ReactJS SPA<br/>(it-job-portal-front-end.vercel.app)"]
    end

    subgraph Render["Render (Docker Container)"]
        BE["Spring Boot 4 / Java 21<br/>REST API (/api/v1.0) + WebSocket"]
    end

    subgraph Aiven["Aiven Cloud"]
        DB[("MySQL 8 (defaultdb)<br/>sslMode=REQUIRED")]
    end

    subgraph External["Dịch vụ bên ngoài (HTTPS 443)"]
        CLD["Cloudinary (CV, Ảnh)"]
        STR["Stripe (Thanh toán & Webhook)"]
        BRV["Brevo API (Gửi Email)"]
    end

    CI["GitHub & Actions (CI/CD)<br/>Lint -> Test -> Build -> Scan -> Deploy"]

    Client -- "HTTPS" --> FE
    Client <-->|"HTTPS (JWT) / WSS"| BE
    BE -- "JDBC / TLS" --> DB
    BE -- "HTTPS" --> CLD
    BE <-->|"Checkout & Webhook"| STR
    BE -- "HTTPS" --> BRV
    CI -. "Auto-Deploy" .-> FE
    CI -. "Deploy Hook" .-> BE
```
