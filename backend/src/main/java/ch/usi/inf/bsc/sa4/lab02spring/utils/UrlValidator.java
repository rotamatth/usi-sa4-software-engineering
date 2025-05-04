package ch.usi.inf.bsc.sa4.lab02spring.utils;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Utility class for URL validation. */
public final class UrlValidator {
  /** Logger Instance for logging */
  private static final Logger LOGGER = LoggerFactory.getLogger(UrlValidator.class);

  /** Set of allowed protocols for URLs */
  private static final Set<String> ALLOWED_PROTOCOLS = Set.of("http", "https");

  /** Set of blocked hosts for URLs */
  private static final Set<String> BLOCKED_HOSTS = Set.of("localhost", "127.0.0.1", "::1");

  /** Suffix for local addresses */
  private static final String LOCAL_SUFFIX = ".local";

  /** Private constructor to prevent instantiation of utility class. */
  private UrlValidator() {
    throw new IllegalStateException("Utility class");
  }

  /**
   * Validates if a given URL string represents a valid external URL. A valid URL must: - Not be
   * null or blank - Have http or https protocol - Not point to localhost or local network - Not be
   * a loopback address
   *
   * @param urlString the URL to validate
   * @return true if URL is valid, false otherwise
   */
  public static boolean isValidUrl(final String urlString) {
    if (urlString == null || urlString.isBlank()) {
      return false;
    }

    try {
      final URI uri = new URI(urlString);
      return isValidProtocol(uri) && isValidHost(uri);
    } catch (URISyntaxException e) {
      LOGGER.error("Invalid URL: {}", urlString, e);
      return false;
    }
  }

  /**
   * Validates if the URI uses an allowed protocol.
   *
   * @param uri the URI to validate
   * @return true if protocol is valid, false otherwise
   */
  private static boolean isValidProtocol(final URI uri) {
    final String scheme = uri.getScheme();
    if (scheme == null) {
      return false;
    }
    return ALLOWED_PROTOCOLS.contains(scheme.toLowerCase(Locale.ENGLISH));
  }

  /**
   * Validates if the URI points to a valid external host.
   *
   * @param uri the URI to validate
   * @return true if host is valid, false otherwise
   */
  private static boolean isValidHost(final URI uri) {
    boolean isValid = false;
    try {
      final String host = uri.getHost();
      if (host != null) {
        final String hostLower = host.toLowerCase(Locale.ENGLISH);
        if (!BLOCKED_HOSTS.contains(hostLower) && !hostLower.endsWith(LOCAL_SUFFIX)) {
          final InetAddress address = InetAddress.getByName(host);
          isValid =
              !address.isLoopbackAddress()
                  && !address.isSiteLocalAddress()
                  && !address.isAnyLocalAddress();
        }
      }
    } catch (UnknownHostException e) {
      LOGGER.warn("Failed to resolve host from URI: {}", uri, e);
    } catch (SecurityException e) {
      LOGGER.error("Security manager blocked host resolution: {}", uri, e);
    }
    return isValid;
  }
}
