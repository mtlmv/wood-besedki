type Props = { productId: string };

export default function ProductInformation({ productId }: Props) {
  return (
    <div className="product-information">
      <details>
        <summary>Описание</summary>
        <div className="information-content">
          {productId === 'dining-table' && <p>Обеденный стол из натурального дерева.</p>}
          <p>Породу, размер и отделку согласуем перед изготовлением.</p>
        </div>
      </details>
      <details>
        <summary>Характеристики</summary>
        <dl className="information-content specifications">
          {['Длина', 'Ширина', 'Высота'].map(label => (
            <div key={label}><dt>{label}</dt><dd>{productId==='dining-table'?[220,90,75][['Длина','Ширина','Высота'].indexOf(label)]+' см':'Уточняется'}</dd></div>
          ))}
          <div><dt>Материал изделия</dt><dd>{productId==='dining-table'?'Дуб':'Натуральное дерево'}</dd></div>
        </dl>
      </details>
    </div>
  );
}
