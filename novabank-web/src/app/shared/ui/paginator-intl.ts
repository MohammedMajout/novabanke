import { MatPaginatorIntl } from '@angular/material/paginator';

export function frenchPaginator(): MatPaginatorIntl {
  const intl = new MatPaginatorIntl();
  intl.itemsPerPageLabel = 'Lignes par page';
  intl.nextPageLabel = 'Page suivante';
  intl.previousPageLabel = 'Page précédente';
  intl.firstPageLabel = 'Première page';
  intl.lastPageLabel = 'Dernière page';
  intl.getRangeLabel = (page, size, length) => {
    if (length === 0 || size === 0) return '0 sur 0';
    const start = page * size + 1;
    const end = Math.min((page + 1) * size, length);
    return `${start} – ${end} sur ${length}`;
  };
  return intl;
}
