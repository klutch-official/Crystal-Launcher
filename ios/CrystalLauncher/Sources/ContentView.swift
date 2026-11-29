import SwiftUI

struct ContentView: View {
    @State private var selectedLogin: String?

    var body: some View {
        ZStack {
            Color(red: 0.035, green: 0.02, blue: 0.07)
                .ignoresSafeArea()

            VStack(spacing: 22) {
                Spacer()

                Image(systemName: "diamond.fill")
                    .font(.system(size: 65))
                    .foregroundStyle(Color.pink)

                Text("Welcome")
                    .font(.system(size: 36, weight: .bold))
                    .foregroundStyle(.white)

                Text("Crystal Launcher")
                    .font(.system(size: 15))
                    .foregroundStyle(.purple.opacity(0.9))

                Spacer()

                Button {
                    selectedLogin = "Local account"
                } label: {
                    Text("Continue with phone")
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.pink)
                        .foregroundStyle(.white)
                        .fontWeight(.bold)
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                }

                Button {
                    selectedLogin = "Ely.by"
                } label: {
                    Text("Continue with Ely.by")
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.purple.opacity(0.35))
                        .foregroundStyle(.white)
                        .fontWeight(.bold)
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                        .overlay {
                            RoundedRectangle(cornerRadius: 14)
                                .stroke(Color.pink.opacity(0.6), lineWidth: 1)
                        }
                }

                Spacer()

                HStack {
                    Text("Privacy Policy")
                    Spacer()
                    Text("Terms of Service")
                }
                .font(.system(size: 12))
                .foregroundStyle(Color.pink.opacity(0.8))
            }
            .padding(28)
        }
        .preferredColorScheme(.dark)
        .alert("Login option selected", isPresented: Binding(
            get: { selectedLogin != nil },
            set: { if !$0 { selectedLogin = nil } }
        )) {
            Button("OK", role: .cancel) {
                selectedLogin = nil
            }
        } message: {
            Text("\(selectedLogin ?? "") login will be implemented next.")
        }
    }
}
