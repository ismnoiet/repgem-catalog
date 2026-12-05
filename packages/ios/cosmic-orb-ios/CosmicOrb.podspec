require "json"

# The version comes from item.json, the single source (the mirror sync tags the repo with the same value).
version = JSON.parse(File.read(File.join(__dir__, "item.json")))["version"]

Pod::Spec.new do |s|
  s.name         = "CosmicOrb"
  s.version      = version
  s.summary      = "A living, voice-reactive orb for SwiftUI: 36 procedural variants, product states, custom themes. Rendered by a Metal shader."
  s.homepage     = "https://github.com/ismnoiet/cosmic-orb-ios"
  s.license      = { :type => "MIT", :file => "LICENSE" }
  s.author       = { "ismnoiet" => "ismnoiet@users.noreply.github.com" }

  # SwiftUI colorEffect + Metal shader library: iOS 17+
  s.platform     = :ios, "17.0"
  s.swift_version = "5.9"

  s.source       = {
    :git => "https://github.com/ismnoiet/cosmic-orb-ios.git",
    :tag => "#{s.version}"
  }

  s.source_files = "Sources/CosmicOrb/**/*.swift"
  s.resource_bundles = { "CosmicOrb" => ["Sources/CosmicOrb/Shaders/*.metal"] }
  s.frameworks   = "SwiftUI"
end
