# thread-safety Specification

## Purpose
TBD - created by archiving change unify-rule-execution-locking. Update Purpose after archive.
## Requirements
### Requirement: Rule execution MUST use unified locking across all API methods

All methods that trigger rule execution (`equivalent()`, `executeParentRule()`, etc.) SHALL use the same locking mechanism to prevent race conditions when the same (source, ruleName) pair is accessed concurrently through different API methods. **The implementation SHOULD minimize overhead on the fast path (cache hit) while maintaining thread safety.**

#### Scenario: Fast path avoids object allocation on cache hit

**Given** a transformation calling `executeParentRule()` for a previously executed rule
**When** the result is already cached in `resolutionCache`
**Then** the method returns immediately without creating `RuleCacheKey` object
**And** no lock acquisition occurs
**Because** cache lookup uses source and ruleName directly

#### Scenario: Unified locking uses consistent lock acquisition

**Given** Thread A calls `equivalent(source, TargetType.class)`
**And** Thread B calls `executeParentRule("RuleName", source)` for the same source
**When** both methods need to acquire a lock
**Then** both wait in the same way, with a timeout and with detection of cycles between threads
**And** both use the same `ruleLocks` ConcurrentHashMap
**Because** consistent lock semantics prevent subtle timing differences

#### Scenario: RuleCacheKey uses identity-based comparison

**Given** two `RuleCacheKey` instances created for the same source EObject
**When** comparing keys for lock lookup
**Then** identity comparison (`source == that.source`) is used instead of `equals()`
**And** `System.identityHashCode(source)` is used instead of `source.hashCode()`
**Because** EMF identity is based on object reference, not structural equality

### Requirement: Unfinished targets MUST NOT be visible to other threads

A lookup SHALL NOT return a target to a thread while another thread executes the rule that creates it. The lookup SHALL wait for the rule.

#### Scenario: Lookup during the creation of a target

**Given** Thread A runs a rule that has created its target but has not set its values yet
**When** Thread B calls `equivalent()` or `equivalentCached()` for the same source
**Then** Thread B waits until the rule of Thread A has finished
**And** Thread B gets the target with all its values

#### Scenario: Two rules in different threads need each other

**Given** Thread A and Thread B each run a rule that needs the target of the other one
**When** waiting would be a deadlock
**Then** the lookup returns the unfinished target without waiting for the timeout

### Requirement: A guard MUST have one result for each source element

The first result of a guard for a source element SHALL be used by every thread.

#### Scenario: Guard that depends on the output of its own rule

**Given** a guard that is true only while the target does not exist
**When** Thread B evaluates it after Thread A has got true and has created the target
**Then** Thread B uses the result of Thread A and gets the target

### Requirement: Deferred writes MUST be visible to reads through proxies

During deferred writes, rules SHALL get proxies only, and a read through a proxy SHALL give the state after the commit for values, list elements and containers.

#### Scenario: Container of a new element

**Given** an element was added to a containment list and the operation is still queued
**When** a rule calls `eContainer()` or the container reference of the element
**Then** it gets the parent

#### Scenario: Target created before the parallel phase

**Given** a target that was created before deferred writes were enabled
**When** a rule gets it with `equivalent()` or from a context attribute
**Then** its writes are queued like the writes on every other target
