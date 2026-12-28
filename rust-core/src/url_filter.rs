use url::Url;

const BLOCKED_DOMAINS: &[&str] = &[
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "adnxs.com",
    "adservice.google.com",
    "adserver.com",
    "taboola.com",
    "outbrain.com",
    "adroll.com",
    "popads.net",
];

pub fn should_block(input: &str) -> bool {
    let parsed = match Url::parse(input) {
        Ok(url) => url,
        Err(_) => return false,
    };
    let host = match parsed.host_str() {
        Some(host) => host.to_ascii_lowercase(),
        None => return false,
    };
    BLOCKED_DOMAINS.iter().any(|domain| {
        host == *domain || host.ends_with(&format!(".{domain}"))
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn blocks_known_ad_host() {
        assert!(should_block("https://doubleclick.net/ad.js"));
    }

    #[test]
    fn allows_normal_host() {
        assert!(!should_block("https://example.com/"));
    }

    #[test]
    fn does_not_block_similar_host() {
        assert!(!should_block("https://notdoubleclick.net/"));
    }
}
