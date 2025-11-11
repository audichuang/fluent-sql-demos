SELECT COUNT(*)
FROM test_users
WHERE 1=1
  [AND user_name ILIKE :username]
  [AND email_address ILIKE :email]
  [AND age_years >= :minAge]
  [AND age_years <= :maxAge]
  [AND is_active = :isActive]
  [AND created_at >= :createdAfter]
  [AND created_at <= :createdBefore]